package com.medicinereminder;

import com.google.firebase.firestore.Exclude;

/**
 * Medicine POJO for Firestore.
 */
public class Medicine {

    private String id; // Firestore document ID
    private String name;
    private String time;
    private boolean taken;

    // Required for Firestore
    public Medicine() {}

    public Medicine(String id, String name, String time, boolean taken) {
        this.id = id;
        this.name = name;
        this.time = time;
        this.taken = taken;
    }

    @Exclude
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public boolean isTaken() { return taken; }
    public void setTaken(boolean taken) { this.taken = taken; }
}
