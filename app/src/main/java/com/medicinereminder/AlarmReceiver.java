package com.medicinereminder;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.PowerManager;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.Calendar;

public class AlarmReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "medicine_reminder_channel_v8";
    private static final String TAG = "AlarmReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        PowerManager.WakeLock wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MedicineReminder:WakeLock");
        wakeLock.acquire(15000);

        try {
            if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
                rescheduleAllAlarms(context);
                return;
            }

            String medicineName = intent.getStringExtra("medicine_name");
            String medicineId = intent.getStringExtra("medicine_id");

            if (medicineName == null || medicineName.isEmpty()) return;

            showNotificationAndPopUp(context, medicineName, medicineId);

        } catch (Exception e) {
            Log.e(TAG, "Error in onReceive", e);
        } finally {
            if (wakeLock.isHeld()) wakeLock.release();
        }
    }

    private void showNotificationAndPopUp(Context context, String medicineName, String medicineId) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Urgent Medicine Alarms", NotificationManager.IMPORTANCE_HIGH);
            nm.createNotificationChannel(channel);
        }

        Intent popUpIntent = new Intent(context, ReminderActivity.class);
        popUpIntent.putExtra("medicine_name", medicineName);
        popUpIntent.putExtra("medicine_id", medicineId);
        popUpIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0);
        PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(context, medicineId != null ? medicineId.hashCode() : 0, popUpIntent, flags);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("💊 Medicine Reminder")
                .setContentText("Time for: " + medicineName)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .setAutoCancel(true);

        nm.notify(medicineId != null ? medicineId.hashCode() : 0, builder.build());
        
        try { context.startActivity(popUpIntent); } catch (Exception ignored) {}
    }

    private void rescheduleAllAlarms(Context context) {
        DatabaseHelper db = DatabaseHelper.getInstance(context);
        db.getMedicinesQuery().get().addOnSuccessListener(queryDocumentSnapshots -> {
            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                Medicine m = doc.toObject(Medicine.class);
                if (m != null) {
                    m.setId(doc.getId());
                    String time = m.getTime();
                    if (time != null && time.contains(":")) {
                        String[] parts = time.split(":");
                        scheduleNewAlarm(context, m.getId(), m.getName(), Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
                    }
                }
            }
        });
    }

    private void scheduleNewAlarm(Context context, String id, String name, int hour, int minute) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.putExtra("medicine_name", name);
        intent.putExtra("medicine_id", id);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0);
        PendingIntent pi = PendingIntent.getBroadcast(context, id.hashCode(), intent, flags);

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 1);

        if (am != null) {
            AlarmManager.AlarmClockInfo info = new AlarmManager.AlarmClockInfo(cal.getTimeInMillis(), pi);
            am.setAlarmClock(info, pi);
        }
    }
}
