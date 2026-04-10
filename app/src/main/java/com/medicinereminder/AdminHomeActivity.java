package com.medicinereminder;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

/**
 * AdminHomeActivity is the dashboard for the Admin role using Firestore.
 */
public class AdminHomeActivity extends AppCompatActivity {

    private RecyclerView   rvMedicines;
    private TextView       tvEmpty;
    private Button         btnAddMedicine, btnLogout;
    private MedicineAdapter adapter;
    private List<Medicine> medicineList;
    private DatabaseHelper  dbHelper;
    private ListenerRegistration firestoreListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);

        rvMedicines   = findViewById(R.id.rvMedicines);
        tvEmpty       = findViewById(R.id.tvEmpty);
        btnAddMedicine = findViewById(R.id.btnAddMedicine);
        btnLogout     = findViewById(R.id.btnLogout);

        dbHelper = DatabaseHelper.getInstance(this);
        medicineList = new ArrayList<>();

        rvMedicines.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MedicineAdapter(this, medicineList, true);
        rvMedicines.setAdapter(adapter);

        btnAddMedicine.setOnClickListener(v -> 
            startActivity(new Intent(AdminHomeActivity.this, AddMedicineActivity.class))
        );

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(AdminHomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (firestoreListener != null) {
            firestoreListener.remove();
        }
    }
}
