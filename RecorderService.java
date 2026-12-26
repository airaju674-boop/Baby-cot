package com.anik.babytumikot;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.MediaRecorder;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.*;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RecorderService extends Service {
    public static final String ACTION_START="start", ACTION_STOP="stop";
    public static final String EXTRA_RESULT_CODE="resultCode", EXTRA_DATA="data";
    private static final int NOTIF_ID=501;
    private MediaRecorder recorder;
    private MediaProjection projection;
    private VirtualDisplay display;
    private boolean recording=false;

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) { stopRecording(); stopSelf(); return START_NOT_STICKY; }
        if (intent != null && ACTION_START.equals(intent.getAction())) {
            Notification n = makeNotification();
            if (Build.VERSION.SDK_INT >= 29) startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION | ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);
            else startForeground(NOTIF_ID, n);
            int code = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED);
            Intent data = intent.getParcelableExtra(EXTRA_DATA);
            try { startRecording(code, data); } catch (Exception e) { stopRecording(); stopSelf(); }
        }
        return START_NOT_STICKY;
    }

    private Notification makeNotification() {
        String channel="recorder_channel";
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c=new NotificationChannel(channel,"Screen recording",NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);
        }
        return new Notification.Builder(this, channel).setContentTitle("বেবি তুমি কট").setContentText("স্ক্রিন রেকর্ডিং চলছে").setSmallIcon(android.R.drawable.presence_video_online).setOngoing(true).build();
    }

    private void startRecording(int resultCode, Intent data) throws Exception {
        MediaProjectionManager mgr=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
        projection=mgr.getMediaProjection(resultCode, data);
        DisplayMetrics dm=new DisplayMetrics();
        WindowManager wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        if (Build.VERSION.SDK_INT >= 30) dm= getResources().getDisplayMetrics(); else wm.getDefaultDisplay().getRealMetrics(dm);
        int width=dm.widthPixels, height=dm.heightPixels;
        if ((width & 1)==1) width--; if ((height & 1)==1) height--;
        int density=dm.densityDpi;

        File dir=new File(getExternalFilesDir(android.os.Environment.DIRECTORY_MOVIES),"BabyTumiKot");
        if (!dir.exists() && !dir.mkdirs()) throw new IllegalStateException("Cannot create output directory");
        String stamp=new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File out=new File(dir,"Chamet_"+stamp+".mp4");

        recorder=new MediaRecorder();
        recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        recorder.setVideoSource(MediaRecorder.VideoSource.SURFACE);
        recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        recorder.setOutputFile(out.getAbsolutePath());
        recorder.setVideoSize(width,height);
        recorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264);
        recorder.setVideoEncodingBitRate(8000000);
        recorder.setVideoFrameRate(30);
        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        recorder.setAudioEncodingBitRate(128000);
        recorder.setAudioSamplingRate(48000);
        recorder.prepare();
        display=projection.createVirtualDisplay("BabyTumiKot",width,height,density,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,recorder.getSurface(),null,null);
        recorder.start(); recording=true;
    }

    private void stopRecording() {
        try { if (recording && recorder!=null) recorder.stop(); } catch (Exception ignored) {}
        recording=false;
        try { if (display!=null) display.release(); } catch(Exception ignored) {}
        try { if (recorder!=null) { recorder.reset(); recorder.release(); } } catch(Exception ignored) {}
        try { if (projection!=null) projection.stop(); } catch(Exception ignored) {}
        display=null; recorder=null; projection=null;
        stopForeground(true);
    }
    @Override public void onDestroy() { stopRecording(); super.onDestroy(); }
    @Override public android.os.IBinder onBind(Intent intent) { return null; }
}
