package com.medicinereminder;

import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * ReminderActivity is the full-screen pop-up for medicine reminders.
 * Snooze functionality has been removed.
 */
public class ReminderActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Stop the foreground service immediately now that the UI is shown
        Intent serviceIntent = new Intent(this, ReminderService.class);
        stopService(serviceIntent);

        // Wake up screen and show over lockscreen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
            KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            if (km != null) km.requestDismissKeyguard(this, null);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                    | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }

        setContentView(R.layout.activity_reminder);

        TextView tvMedName = findViewById(R.id.tvMedicineNamePop);
        Button btnTaken = findViewById(R.id.btnTakenPop);

        String medName = getIntent().getStringExtra("medicine_name");
        String medId = getIntent().getStringExtra("medicine_id");
        
        if (medName != null) tvMedName.setText(medName);

        btnTaken.setOnClickListener(v -> {
            if (medId != null) {
                DatabaseHelper.getInstance(this).markAsTaken(medId, true);
            }
            Toast.makeText(this, "Medicine marked as taken", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
