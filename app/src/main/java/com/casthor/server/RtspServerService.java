package com.casthor.server;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.MediaRecorder;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Surface;

import androidx.core.app.NotificationCompat;

import com.casthor.R;
import com.casthor.ui.MainActivity;
import com.casthor.utils.NetworkUtils;
import com.pedro.common.ConnectChecker;
import com.pedro.common.VideoCodec;
import com.pedro.encoder.input.sources.audio.MicrophoneSource;
import com.pedro.encoder.input.sources.video.Camera2Source;
import com.pedro.encoder.utils.gl.AspectRatioMode;
import com.pedro.rtspserver.RtspServerStream;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

public class RtspServerService extends Service implements ConnectChecker {

    private static final String TAG = "CastThor";
    private static final String CHANNEL_ID = "CastThorChannel";
    private static final int NOTIFICATION_ID = 1;
    public static final String ACTION_STOP_STREAM = "com.casthor.action.STOP_STREAM";

    private static final int DEFAULT_WIDTH = 1920;
    private static final int DEFAULT_HEIGHT = 1080;
    private static final int AUDIO_BITRATE = 128 * 1024;
    private static final int AUDIO_SAMPLE_RATE = 44100;

    private final IBinder binder = new LocalBinder();
    private RtspServerStream rtspServer;
    private MicrophoneSource microphoneSource;
    private Surface previewSurface;
    private int previewWidth = 0;
    private int previewHeight = 0;
    private boolean previewPrepared = false;
    private boolean portraitMode = false;
    private int port = 8554;
    private boolean isRunning = false;
    private int streamWidth = DEFAULT_WIDTH;
    private int streamHeight = DEFAULT_HEIGHT;
    private int streamFps = 30;
    private String streamCodec = "H264";
    private String authUser = null;
    private String authPass = null;
    private boolean isAudioMuted = false;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<LogListener> logListeners = new CopyOnWriteArrayList<>();

    public interface LogListener {
        void onNewLog(String message, boolean isError);
        void onStatusChanged(boolean running);
        void onStatsUpdate(int clients, long bitrate);
    }

    public class LocalBinder extends Binder {
        public RtspServerService getService() { return RtspServerService.this; }
    }

    public void setStreamOptions(int width, int height, int fps, String codec) {
        this.streamWidth = width;
        this.streamHeight = height;
        this.streamFps = fps;
        this.streamCodec = codec;
    }

    public void setPort(int port) {
        if (this.port == port) return;
        this.port = port;
        // The port is fixed when RtspServer is constructed, so rebuild the server
        // instance while nothing is being streamed.
        if (rtspServer != null && !isRunning) {
            disposeServer();
        }
    }

    public void setAuth(String user, String pass) {
        this.authUser = (user == null || user.isEmpty()) ? null : user;
        this.authPass = (pass == null || pass.isEmpty()) ? null : pass;
        if (rtspServer != null) {
            rtspServer.getStreamClient().setAuthorization(authUser, authPass);
        }
    }

    public void setPortraitMode(boolean portrait) {
        if (this.portraitMode == portrait) return;
        this.portraitMode = portrait;
        // While streaming the orientation is locked by the UI. During preview,
        // rebuild the preview pipeline so the video is rotated and sized correctly.
        if (rtspServer != null && !isRunning) {
            Surface surface = (previewSurface != null && previewSurface.isValid()) ? previewSurface : null;
            int width = previewWidth;
            int height = previewHeight;
            disposeServer();
            if (surface != null) {
                startPreviewOnSurface(surface, width, height);
            }
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(NOTIFICATION_ID, createNotification("CasThor Service Active"));
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP_STREAM.equals(intent.getAction())) {
            boolean wasRunning = isRunning;
            shutdownService();
            if (wasRunning) {
                addLog("Stream Stopped", false);
            }
            return START_NOT_STICKY;
        }
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    private long currentBitrate = 0;

    /**
     * Attach (or attach again) the visible preview surface. While streaming this
     * only reattaches the preview output: the offscreen encoder keeps running
     * even when the activity is hidden and the SurfaceView is destroyed.
     */
    public void setPreviewSurface(Surface surface, int width, int height) {
        if (surface == null || !surface.isValid()) return;
        previewSurface = surface;
        previewWidth = width;
        previewHeight = height;
        startPreviewOnSurface(surface, width, height);
    }

    /**
     * Detach the visible preview. If a stream is running the camera and encoder
     * continue in the background; if only preview was active the camera is released.
     */
    public void clearPreviewSurface() {
        previewSurface = null;
        if (rtspServer != null && rtspServer.isOnPreview()) {
            try {
                rtspServer.stopPreview();
            } catch (Exception e) {
                addLog("Preview Stop: " + e.getMessage(), false);
            }
        }
    }

    public void onActivityHidden() {
        clearPreviewSurface();
    }

    private void startPreviewOnSurface(Surface surface, int width, int height) {
        if (surface == null || !surface.isValid()) return;
        try {
            RtspServerStream server = ensureServer();
            if (server.isOnPreview()) {
                server.getGlInterface().setPreviewResolution(width, height);
                return;
            }
            if (server.isStreaming()) {
                server.startPreview(surface, width, height);
                return;
            }
            if (!previewPrepared) {
                int rotation = portraitMode ? 90 : 0;
                boolean prepared = server.prepareVideo(
                        DEFAULT_WIDTH, DEFAULT_HEIGHT, 2500 * 1024, 30, 2, rotation);
                if (!prepared) {
                    addLog("Preview Error: Unsupported resolution", true);
                    return;
                }
                previewPrepared = true;
            }
            server.startPreview(surface, width, height);
            addLog("Preview Active @ 30fps", false);
        } catch (Exception e) {
            addLog("Preview Error: " + e.getMessage(), true);
        }
    }

    private RtspServerStream ensureServer() {
        if (rtspServer == null) {
            microphoneSource = new MicrophoneSource(MediaRecorder.AudioSource.DEFAULT);
            rtspServer = new RtspServerStream(
                    getApplicationContext(), port, this,
                    new Camera2Source(getApplicationContext()), microphoneSource);
            rtspServer.getGlInterface().setAspectRatioMode(AspectRatioMode.Fill);
            rtspServer.getStreamClient().setAuthorization(authUser, authPass);
            if (isAudioMuted) microphoneSource.mute();
        }
        return rtspServer;
    }

    private void disposeServer() {
        if (rtspServer != null) {
            try {
                rtspServer.release();
            } catch (Exception e) {
                addLog("Server Release: " + e.getMessage(), false);
            }
            rtspServer = null;
        }
        previewPrepared = false;
    }

    public void startServer() {
        if (isRunning) return;
        try {
            RtspServerStream server = ensureServer();
            Surface surface = (previewSurface != null && previewSurface.isValid()) ? previewSurface : null;

            if (server.isOnPreview()) {
                server.stopPreview();
            }

            int rotation = portraitMode ? 90 : 0;
            int bitrate = 1000 * 1024;
            if (streamWidth >= 2560) bitrate = 5000 * 1024;
            else if (streamWidth >= 1920) bitrate = 3500 * 1024;
            else if (streamWidth >= 1280) bitrate = 2000 * 1024;
            else if (streamWidth >= 854) bitrate = 1000 * 1024;

            server.setVideoCodec(streamCodec.equals("H265") ? VideoCodec.H265 : VideoCodec.H264);
            server.getStreamClient().setAuthorization(authUser, authPass);

            int gopInterval = 1;
            boolean isVideoPrepared = server.prepareVideo(
                    streamWidth, streamHeight, bitrate, streamFps, gopInterval, rotation);
            if (!isVideoPrepared) {
                addLog("Stream Error: Unsupported video resolution", true);
                return;
            }

            boolean isAudioPrepared = server.prepareAudio(
                    AUDIO_SAMPLE_RATE, true, AUDIO_BITRATE, true, true);
            if (!isAudioPrepared) {
                addLog("Stream Error: Unsupported audio configuration", true);
                return;
            }

            previewPrepared = false;
            if (surface != null) {
                try {
                    server.startPreview(surface, previewWidth, previewHeight);
                } catch (Exception e) {
                    addLog("Preview Error: " + e.getMessage(), true);
                }
            }

            server.startStream();
            if (isAudioMuted) microphoneSource.mute();

            isRunning = true;
            // If the notification "Stop stream" action ran while this activity was
            // still bound, shutdownService() called stopForeground() and stopSelf():
            // the service survived only through the binding. Re-promote it to a
            // started foreground service so it and the stream survive onStop().
            ensureForeground();
            notifyStatus(true);

            String ip = NetworkUtils.getIPAddress();
            addLog("RTSP: rtsp://" + ip + ":" + port + "/stream", false);
            addLog(String.format(Locale.US, "PROFILE: %dp @ %d FPS | GOP: %ds",
                    Math.min(streamWidth, streamHeight), streamFps, gopInterval), false);
            addLog(String.format(Locale.US, "Codec: %s | Audio: 44.1kHz", streamCodec), false);
        } catch (Exception e) {
            addLog("Error: " + e.getMessage(), true);
        }
    }

    public void stopServer() {
        if (rtspServer != null && rtspServer.isStreaming()) {
            try {
                rtspServer.stopStream();
            } catch (Exception e) {
                addLog("Error: " + e.getMessage(), true);
            }
        }
        isRunning = false;
        notifyStatus(false);
        addLog("Stream Stopped", false);
    }

    public void setAudioMuted(boolean mute) {
        this.isAudioMuted = mute;
        if (microphoneSource != null) {
            if (mute) microphoneSource.mute();
            else microphoneSource.unMute();
        }
        addLog(mute ? "Microphone MUTED" : "Microphone ON", false);
    }

    public boolean isAudioMuted() { return isAudioMuted; }

    @Override public void onConnectionStarted(String url) {
        addLog("Client connecting: " + url, false);
    }
    @Override public void onConnectionSuccess() {
        addLog("VLC CONNECTED", false);
        updateStats();
    }
    @Override public void onConnectionFailed(String reason) { addLog("Failed: " + reason, true); }
    @Override public void onDisconnect() {
        addLog("VLC Disconnected", false);
        updateStats();
    }

    private void updateStats() {
        int clients = (rtspServer != null && rtspServer.getStreamClient() != null)
                ? rtspServer.getStreamClient().getNumClients() : 0;
        for (LogListener l : logListeners) l.onStatsUpdate(clients, currentBitrate);
    }

    @Override public void onNewBitrate(long bitrate) {
        currentBitrate = bitrate;
        updateStats();
    }
    @Override public void onAuthError() {
        addLog("Auth ERROR: Invalid credentials", true);
    }
    @Override public void onAuthSuccess() {
        addLog("Auth SUCCESS", false);
    }

    private void addLog(String m, boolean e) {
        String time = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        String msg = "[" + time + "] " + m;
        mainHandler.post(() -> { for (LogListener l : logListeners) l.onNewLog(msg, e); });
    }

    public void addLogListener(LogListener l) { logListeners.add(l); }
    public void removeLogListener(LogListener l) { logListeners.remove(l); }
    private void notifyStatus(boolean r) { mainHandler.post(() -> { for (LogListener l : logListeners) l.onStatusChanged(r); }); }

    private void ensureForeground() {
        Intent selfIntent = new Intent(this, RtspServerService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(selfIntent);
        } else {
            startService(selfIntent);
        }
        startForeground(NOTIFICATION_ID, createNotification("CasThor RTSP - Streaming"));
    }

    private void shutdownService() {
        boolean wasRunning = isRunning;
        isRunning = false;
        if (wasRunning) notifyStatus(false);
        previewSurface = null;
        disposeServer();
        stopForeground(STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        if (!isRunning) {
            shutdownService();
        }
        super.onTaskRemoved(rootIntent);
    }

    @Override
    public void onDestroy() {
        disposeServer();
        mainHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "CasThor RTSP", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    private Notification createNotification(String text) {
        Intent openIntent = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPendingIntent = PendingIntent.getActivity(
                this, 0, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent stopIntent = new Intent(this, RtspServerService.class)
                .setAction(ACTION_STOP_STREAM);
        PendingIntent stopPendingIntent = PendingIntent.getService(
                this, 1, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("CasThor RTSP")
                .setContentText(text)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setOngoing(true)
                .setContentIntent(openPendingIntent)
                .addAction(android.R.drawable.ic_media_pause,
                        getString(R.string.stop_stream_action), stopPendingIntent)
                .build();
    }

    public boolean isRunning() { return isRunning; }
}
