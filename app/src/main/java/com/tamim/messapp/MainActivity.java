package com.tamim.messapp;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;

public class MainActivity extends Activity {
    private WebView web;
    private static final String VERSION_URL = "https://raw.githubusercontent.com/mdtamimapps/mess-apk/main/version.json";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);

        web = new WebView(this);
        web.setBackgroundColor(0xFF0B1424); // অ্যাপের ব্যাকগ্রাউন্ড কালার
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false); 
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        
        // 🔥 নতুন: অ্যাপ দ্রুত লোড হওয়ার জন্য ক্যাশ এবং পারফরম্যান্স সেটিংস
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setDatabaseEnabled(true);
        if (Build.VERSION.SDK_INT >= 19) {
            web.setLayerType(WebView.LAYER_TYPE_HARDWARE, null); 
        }

        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient()); 

        // 🔥 এখানে তোমার ওয়েবসাইটের লিংক
        web.loadUrl("https://mess-app.mdtamimapps.workers.dev/");

        createNotificationChannel();
        scheduleAlarm(this);

        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        }

        checkAppUpdate(); // অ্যাপ ওপেন হলেই আপডেট চেক করবে
    }

    // আপডেট চেক করার ফাংশন
    private void checkAppUpdate() {
        new Thread(() -> {
            try {
                URL url = new URL(VERSION_URL);
                BufferedReader in = new BufferedReader(new InputStreamReader(url.openStream()));
                StringBuilder json = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) json.append(line);
                in.close();

                JSONObject obj = new JSONObject(json.toString());
                String latestVersion = obj.getString("version");
                String downloadUrl = obj.getString("url");

                String currentVersion = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;

                if (!currentVersion.equals(latestVersion)) {
                    runOnUiThread(() -> showUpdateDialog(latestVersion, downloadUrl));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    // পপ-আপ ডায়ালগ
    private void showUpdateDialog(String newVersion, String downloadUrl) {
        new AlertDialog.Builder(this)
            .setTitle("নতুন আপডেট এসেছে!")
            .setMessage("অ্যাপের নতুন ভার্সন (" + newVersion + ") পাওয়া গেছে। দয়া করে আপডেট করুন।")
            .setPositiveButton("ডাউনলোড করুন", (dialog, which) -> {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(downloadUrl));
                startActivity(browserIntent);
            })
            .setNegativeButton("পরে", null)
            .setCancelable(false)
            .show();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel("mess_channel", "Mess Reminder", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Daily reminder to update mess");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    public static void scheduleAlarm(Context context) {
        android.app.AlarmManager alarmManager = (android.app.AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, AlarmReceiver.class);
        android.app.PendingIntent pendingIntent = android.app.PendingIntent.getBroadcast(context, 0, intent, android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);

        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 22); // রাত ১০ টা
        calendar.set(java.util.Calendar.MINUTE, 0);
        calendar.set(java.util.Calendar.SECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(java.util.Calendar.DAY_OF_YEAR, 1); 
        }

        if (alarmManager != null) {
            try {
                if (Build.VERSION.SDK_INT >= 31 && !alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
                } else {
                    alarmManager.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
                }
            } catch (SecurityException e) {
                alarmManager.setAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            }
        }
    }
    
    @Override
    public void onBackPressed() {
        if (web.canGoBack()) { web.goBack(); } else { super.onBackPressed(); }
    }
}
