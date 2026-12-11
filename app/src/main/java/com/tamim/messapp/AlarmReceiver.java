package com.tamim.messapp;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        
        Intent openApp = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, openApp, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder builder;
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            builder = new Notification.Builder(context, "mess_channel");
        } else {
            builder = new Notification.Builder(context);
        }

        builder.setContentTitle("মেস অ্যাপ রিমাইন্ডার")
               .setContentText("আজকের মেসের হিসাব আপডেট করেছেন?")
               .setSmallIcon(R.drawable.ic_launcher) 
               .setAutoCancel(true)
               .setContentIntent(pendingIntent);

        if (notificationManager != null) {
            notificationManager.notify(1, builder.build());
        }

        // কালকের দিনের জন্য আবার অ্যালার্ম সেট করে দেবে
        MainActivity.scheduleAlarm(context);
    }
}
