package com.rupeetrack.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.webkit.JavascriptInterface;

public class Reminders {
    private final Context context;

    Reminders(Context context) { this.context = context.getApplicationContext(); }

    static SharedPreferences store(Context c) { return c.getSharedPreferences("reminders", Context.MODE_PRIVATE); }

    private static PendingIntent intent(Context c, int id, String title) {
        Intent i = new Intent(c, ReminderReceiver.class).putExtra("id", id).putExtra("title", title);
        return PendingIntent.getBroadcast(c, id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void set(Context c, int id, long at, String title) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, intent(c, id, title));
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, intent(c, id, title));
        }
    }

    @JavascriptInterface
    public void schedule(int id, String at, String title) {
        store(context).edit().putString(String.valueOf(id), at + "|" + title).apply();
        set(context, id, Long.parseLong(at), title);
    }

    @JavascriptInterface
    public void cancel(int id) {
        store(context).edit().remove(String.valueOf(id)).apply();
        ((AlarmManager) context.getSystemService(Context.ALARM_SERVICE)).cancel(intent(context, id, ""));
    }
}
