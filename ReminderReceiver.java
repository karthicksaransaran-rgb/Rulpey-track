package com.rupeetrack.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import java.util.Map;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        SharedPreferences prefs = Reminders.store(c);
        if (Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())) {
            long now = System.currentTimeMillis();
            for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
                try {
                    String[] v = e.getValue().toString().split("\\|", 2);
                    long at = Long.parseLong(v[0]);
                    if (at > now) {
                        Reminders.set(c, Integer.parseInt(e.getKey()), at, v.length > 1 ? v[1] : "Reminder");
                    } else {
                        prefs.edit().remove(e.getKey()).apply();
                    }
                } catch (Exception ignored) {
                    prefs.edit().remove(e.getKey()).apply();
                }
            }
            return;
        }
        int id = i.getIntExtra("id", 0);
        String title = i.getStringExtra("title");
        if (title == null || title.trim().isEmpty()) title = "You have a RupeeTrack reminder";

        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel("reminders", "Reminders", NotificationManager.IMPORTANCE_HIGH));
            b = new Notification.Builder(c, "reminders");
        } else {
            b = new Notification.Builder(c).setPriority(Notification.PRIORITY_HIGH).setDefaults(Notification.DEFAULT_ALL);
        }
        PendingIntent open = PendingIntent.getActivity(c, id, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        nm.notify(id, b.setSmallIcon(R.drawable.icon)
                .setContentTitle("RupeeTrack Reminder")
                .setContentText(title)
                .setContentIntent(open)
                .setAutoCancel(true)
                .build());
        prefs.edit().remove(String.valueOf(id)).apply();
    }
}
