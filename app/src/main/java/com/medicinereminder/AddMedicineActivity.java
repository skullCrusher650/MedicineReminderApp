package com.medicinereminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class AddMedicineActivity extends AppCompatActivity {

    private EditText etMedicineName;
    private TextView tvSelectedTime, tvTitle;
    private Button   btnPickTime, btnSave, btnCancel;

    private String selectedTime = ""; 
    private int    selectedHour   = -1;
    private int    selectedMinute = -1;
    private String editMedId      = null;
    private boolean isEditMode    = false;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medicine);

        etMedicineName = findViewById(R.id.etMedicineName);
        tvSelectedTime = findViewById(R.id.tvSelectedTime);
        tvTitle        = findViewById(R.id.tvTitle);
        btnPickTime    = findViewById(R.id.btnPickTime);
        btnSave        = findViewById(R.id.btnSave);
        btnCancel      = findViewById(R.id.btnCancel);

        dbHelper = DatabaseHelper.getInstance(this);

        Intent intent = getIntent();
        if (intent.hasExtra("isEdit")) {
            isEditMode = true;
            editMedId = intent.getStringExtra("medId");
            etMedicineName.setText(intent.getStringExtra("medName"));
            selectedTime = intent.getStringExtra("medTime");
            
            if (selectedTime != null && selectedTime.contains(":")) {
                String[] parts = selectedTime.split(":");
                selectedHour = Integer.parseInt(parts[0]);
                selectedMinute = Integer.parseInt(parts[1]);
                tvSelectedTime.setText("Selected Time: " + formatTo12Hr(selectedHour, selectedMinute));
            }
            btnSave.setText("Update Medicine");
            if (tvTitle != null) tvTitle.setText("Edit Medicine");
        }

        btnPickTime.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            int hour   = (selectedHour != -1) ? selectedHour : cal.get(Calendar.HOUR_OF_DAY);
            int minute = (selectedMinute != -1) ? selectedMinute : cal.get(Calendar.MINUTE);

            new TimePickerDialog(this, (view, h, m) -> {
                selectedHour   = h;
                selectedMinute = m;
                selectedTime   = String.format(Locale.getDefault(), "%02d:%02d", h, m);
                tvSelectedTime.setText("Selected Time: " + formatTo12Hr(h, m));
            }, hour, minute, false).show();
        });

        btnSave.setOnClickListener(v -> saveMedicine());
        btnCancel.setOnClickListener(v -> finish());
    }

    private String formatTo12Hr(int hour, int minute) {
        String amPm = (hour >= 12) ? "PM" : "AM";
        int h = (hour > 12) ? hour - 12 : (hour == 0 ? 12 : hour);
        return String.format(Locale.getDefault(), "%02d:%02d %s", h, minute, amPm);
    }

    private void saveMedicine() {
        String name = etMedicineName.getText().toString().trim();
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(selectedTime)) {
            Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isEditMode) {
            dbHelper.updateMedicine(editMedId, name, selectedTime);
            scheduleAlarm(editMedId, name, selectedHour, selectedMinute);
            Toast.makeText(this, "Medicine updated", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            dbHelper.addMedicine(name, selectedTime, documentReference -> {
                scheduleAlarm(documentReference.getId(), name, selectedHour, selectedMinute);
                Toast.makeText(AddMedicineActivity.this, "Medicine added", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }

    private void scheduleAlarm(String medicineId, String name, int hour, int minute) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(i);
                return;
            }
        }

        // Target ReminderService directly
        Intent intent = new Intent(this, ReminderService.class);
        intent.putExtra("medicine_name", name);
        intent.putExtra("medicine_id", medicineId);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent pendingIntent;
        int requestCode = (medicineId != null) ? medicineId.hashCode() : 0;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            pendingIntent = PendingIntent.getForegroundService(this, requestCode, intent, flags);
        } else {
            pendingIntent = PendingIntent.getService(this, requestCode, intent, flags);
        }

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        AlarmManager.AlarmClockInfo info = new AlarmManager.AlarmClockInfo(calendar.getTimeInMillis(), pendingIntent);
        alarmManager.setAlarmClock(info, pendingIntent);
    }
}
