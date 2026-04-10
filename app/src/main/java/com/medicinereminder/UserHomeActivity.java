package com.medicinereminder;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

/**
 * UserHomeActivity is the dashboard for the User role using Firestore.
 */
public class UserHomeActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 112;
    private static final int OVERLAY_PERMISSION_REQ_CODE = 1234;

    private RecyclerView   rvMedicines;
    private TextView       tvEmpty;
    private Button         btnLogout;
    private MedicineAdapter adapter;
    private List<Medicine> medicineList;
    private DatabaseHelper  dbHelper;
    private ListenerRegistration firestoreListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_home);

        rvMedicines = findViewById(R.id.rvMedicines);
        tvEmpty     = findViewById(R.id.tvEmpty);
        btnLogout   = findViewById(R.id.btnLogout);

        dbHelper = DatabaseHelper.getInstance(this);
        medicineList = new ArrayList<>();

        rvMedicines.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MedicineAdapter(this, medicineList, false);
        rvMedicines.setAdapter(adapter);

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(UserHomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        checkNotificationPermission();
        checkOverlayPermission();
        checkBatteryOptimization();
        startListening();
    }

    private void startListening() {
        firestoreListener = dbHelper.getMedicinesQuery().addSnapshotListener((value, error) -> {
            if (error != null) return;
            if (value != null) {
                medicineList.clear();
                for (DocumentSnapshot doc : value.getDocuments()) {
                    Medicine med = doc.toObject(Medicine.class);
                    if (med != null) {
                        med.setId(doc.getId());
                        medicineList.add(med);
                    }
                }
                adapter.notifyDataSetChanged();
                
                if (medicineList.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    rvMedicines.setVisibility(View.GONE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    rvMedicines.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, PERMISSION_REQUEST_CODE);
            }
        }
    }

    private void checkOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, OVERLAY_PERMISSION_REQ_CODE);
            }
        }
    }

    private void checkBatteryOptimization() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm != null && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
                Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                intent.setData(Uri.parse("package:" + getPackageName()));
                try {
                    startActivity(intent);
                } catch (Exception e) {}
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (firestoreListener != null) firestoreListener.remove();
    }
}
