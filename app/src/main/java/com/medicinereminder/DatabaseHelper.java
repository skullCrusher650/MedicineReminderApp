package com.medicinereminder;

import android.content.Context;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

/**
 * DatabaseHelper now manages Firebase Firestore instead of SQLite.
 */
public class DatabaseHelper {

    private static final String COLLECTION_NAME = "medicines";
    private static DatabaseHelper instance;
    private final FirebaseFirestore db;
    private final CollectionReference medicinesRef;

    private DatabaseHelper() {
        db = FirebaseFirestore.getInstance();
        medicinesRef = db.collection(COLLECTION_NAME);
    }

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper();
        }
        return instance;
    }

    public void addMedicine(String name, String time, com.google.android.gms.tasks.OnSuccessListener<com.google.firebase.firestore.DocumentReference> successListener) {
        Medicine medicine = new Medicine(null, name, time, false);
        medicinesRef.add(medicine).addOnSuccessListener(successListener);
    }

    public void updateMedicine(String id, String name, String time) {
        medicinesRef.document(id).update("name", name, "time", time);
    }

    public void markAsTaken(String id, boolean isTaken) {
        medicinesRef.document(id).update("taken", isTaken);
    }

    public void deleteMedicine(String id) {
        medicinesRef.document(id).delete();
    }

    public Query getMedicinesQuery() {
        return medicinesRef.orderBy("time", Query.Direction.ASCENDING);
    }
}
