package com.anik.babytumikot;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Bundle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int REQ_CAPTURE = 4101;
    private static final int REQ_PERMS = 4102;
    private TextView status;
    private Button start, stop;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(28, 48, 28, 28);
        root.setBackgroundColor(0xFF111827);

        TextView title = new TextView(this);
        title.setText("বেবি তুমি কট"); title.setTextSize(28); title.setTextColor(0xFFFFFFFF);
        title.setGravity(Gravity.CENTER); title.setPadding(0, 20, 0, 10);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView sub = new TextView(this);
        sub.setText("CHAMET SCREEN RECORDER"); sub.setTextSize(12); sub.setTextColor(0xFFCBD5E1);
        sub.setGravity(Gravity.CENTER); sub.setPadding(0, 0, 0, 36);
        root.addView(sub, new LinearLayout.LayoutParams(-1, -2));

        status = new TextView(this);
        status.setText("রেকর্ডিং শুরু করতে নিচের বাটনে চাপ দিন।\nস্ক্রিন ও মাইক্রোফোন রেকর্ড হবে।");
        status.setTextSize(16); status.setTextColor(0xFFFFFFFF); status.setGravity(Gravity.CENTER);
        status.setPadding(12, 20, 12, 40);
        root.addView(status, new LinearLayout.LayoutParams(-1, -2));

        start = new Button(this); start.setText("●  রেকর্ডিং শুরু করুন");
        stop = new Button(this); stop.setText("■  রেকর্ডিং বন্ধ করুন"); stop.setEnabled(false);
        root.addView(start, new LinearLayout.LayoutParams(-1, -2));
        root.addView(stop, new LinearLayout.LayoutParams(-1, -2));

        TextView note = new TextView(this);
        note.setText("ভিডিও MP4 হিসেবে Movies/BabyTumiKot ফোল্ডারে সেভ হবে।\nঅপর পক্ষের অডিও ফোনের স্পিকার থেকে মাইক্রোফোনে ধরা পড়তে পারে; সব কল/ফোনে নিশ্চয়তা নেই।");
        note.setTextColor(0xFFCBD5E1); note.setTextSize(13); note.setGravity(Gravity.CENTER);
        note.setPadding(0, 36, 0, 0);
        root.addView(note, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);

        start.setOnClickListener(v -> beginCapture());
        stop.setOnClickListener(v -> {
            Intent i = new Intent(this, RecorderService.class).setAction(RecorderService.ACTION_STOP);
            startService(i); start.setEnabled(true); stop.setEnabled(false);
            status.setText("রেকর্ডিং বন্ধের অনুরোধ পাঠানো হয়েছে। ভিডিও সেভ হচ্ছে।");
        });
        requestNeededPermissions();
    }

    private void requestNeededPermissions() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_PERMS);
        }
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_PERMS + 1);
        }
    }

    private void beginCapture() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "মাইক্রোফোন অনুমতি দিন", Toast.LENGTH_LONG).show(); requestNeededPermissions(); return;
        }
        MediaProjectionManager m = (MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
        startActivityForResult(m.createScreenCaptureIntent(), REQ_CAPTURE);
    }

    @Override protected void onActivityResult(int req, int result, Intent data) {
        super.onActivityResult(req, result, data);
        if (req == REQ_CAPTURE) {
            if (result == RESULT_OK && data != null) {
                Intent i = new Intent(this, RecorderService.class);
                i.setAction(RecorderService.ACTION_START);
                i.putExtra(RecorderService.EXTRA_RESULT_CODE, result);
                i.putExtra(RecorderService.EXTRA_DATA, data);
                if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
                start.setEnabled(false); stop.setEnabled(true);
                status.setText("রেকর্ডিং চলছে…\nChamet-এ ফিরে যান।");
            } else Toast.makeText(this, "স্ক্রিন রেকর্ডিং অনুমতি দেওয়া হয়নি", Toast.LENGTH_LONG).show();
        }
    }
}
