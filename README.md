# 💊 Medicine Reminder App — Complete Android Project

## Project Overview
A fully functional Android app built in Java for Android Studio.
- **Role-based login** (Admin / User)
- **Admin** adds medicines with a time reminder
- **User** views medicines and marks them as taken
- **SQLite** database for persistence
- **AlarmManager + BroadcastReceiver** for daily notifications

---

## 📁 Project Structure

```
MedicineReminderApp/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/medicinereminder/
│       │   ├── LoginActivity.java
│       │   ├── AdminHomeActivity.java
│       │   ├── UserHomeActivity.java
│       │   ├── AddMedicineActivity.java
│       │   ├── DatabaseHelper.java
│       │   ├── Medicine.java
│       │   ├── MedicineAdapter.java
│       │   └── AlarmReceiver.java
│       └── res/
│           ├── layout/
│           │   ├── activity_login.xml
│           │   ├── activity_admin_home.xml
│           │   ├── activity_user_home.xml
│           │   ├── activity_add_medicine.xml
│           │   └── medicine_card.xml
│           ├── drawable/
│           │   ├── btn_primary_bg.xml
│           │   ├── btn_green_bg.xml
│           │   ├── btn_green_small_bg.xml
│           │   ├── btn_white_bg.xml
│           │   ├── btn_outline_bg.xml
│           │   ├── edit_text_bg.xml
│           │   └── circle_bg.xml
│           └── values/
│               ├── colors.xml
│               ├── strings.xml
│               └── themes.xml
├── build.gradle
└── settings.gradle
```

---

## 🚀 How to Import into Android Studio

1. Open **Android Studio** → `File → Open`
2. Select the `MedicineReminderApp` folder
3. Wait for Gradle sync to finish
4. Click ▶ **Run** on your emulator or device

---

## 🔑 Login Credentials

| Role  | Email | Password |
|-------|-------|----------|
| Admin | admin | 1234     |
| User  | user  | 1234     |

---

## 🗺️ Navigation Flow

```
LoginActivity
    ├──[Admin]──▶ AdminHomeActivity ──▶ AddMedicineActivity
    │                    ▲__________________________|
    └──[User]───▶ UserHomeActivity (view only)
```

---

## 📖 Code Explanation

### 1. `Medicine.java` — Model / POJO
```
A simple Java class with 3 fields:
  - int id       → auto-incremented DB row ID
  - String name  → medicine name
  - String time  → reminder time (HH:mm format)

Getters and setters are provided for all fields.
```

### 2. `DatabaseHelper.java` — SQLite Manager
```
Key design decisions:
  - Singleton pattern: getInstance(context) prevents multiple DB connections
  - onCreate(): Creates the 'medicines' table once on first run
  - onUpgrade(): Drops & recreates table when DB_VERSION is bumped
  - addMedicine(): Validates input, inserts row, returns row ID
  - getAllMedicines(): Cursor → List<Medicine> with null safety
  - deleteMedicine(): Deletes by ID (used if you add admin delete feature)

⚠️  NOT registered in AndroidManifest.xml — it's not an Android component.
```

### 3. `LoginActivity.java` — Entry Point
```
- Reads email, password, and selected RadioButton role
- Validates: empty fields → setError(), no role → Toast
- Matches against hardcoded admin/user credentials
- On success: startActivity() + finish() (prevents back-press returning to login)
- Navigates to AdminHomeActivity or UserHomeActivity
```

### 4. `AdminHomeActivity.java` — Admin Dashboard
```
- Shows all medicines in a RecyclerView (admin preview, no "Mark as Taken")
- onResume() reloads the list every time you return from AddMedicineActivity
  → This is how newly added medicines appear immediately
- "Add Medicine" button opens AddMedicineActivity
- "Logout" clears the back stack with FLAG_ACTIVITY_CLEAR_TASK
```

### 5. `UserHomeActivity.java` — User Dashboard
```
- Same structure as AdminHomeActivity but:
  → No "Add Medicine" button
  → Adapter initialized with showMarkTaken = true
  → Cards show the "Mark as Taken" button
- onResume() also reloads in case admin added medicines while user was active
```

### 6. `AddMedicineActivity.java` — Add Medicine Form
```
- EditText for medicine name
- TimePickerDialog for selecting reminder time (24-hour format)
- Validation: name empty → setError(), no time selected → Toast
- On save:
    1. Calls dbHelper.addMedicine(name, time) → gets row ID
    2. Calls scheduleAlarm() with that ID as unique request code
    3. Calls finish() → triggers onResume() in AdminHomeActivity
- scheduleAlarm():
    → Builds a Calendar object for the chosen time
    → If time has already passed today, adds 1 day (avoids missed alarms)
    → Uses AlarmManager.setRepeating() for daily reminders
    → Wrapped in try-catch so alarm failure doesn't crash the app
```

### 7. `MedicineAdapter.java` — RecyclerView Adapter
```
Constructor params:
  - context         → for Toast and LayoutInflater
  - List<Medicine>  → data
  - showMarkTaken   → boolean flag (true for User, false for Admin)

onCreateViewHolder(): Inflates medicine_card.xml
onBindViewHolder():
  - Sets name and time text
  - Shows/hides btnMarkTaken based on showMarkTaken flag
  - On "Mark as Taken" click:
      → Button text changes to "✓ Taken"
      → Button is disabled (can't take twice in same session)
      → Card alpha reduced to 0.6 (visual feedback)
      → Toast shown

getItemCount(): Returns 0 if list is null (crash prevention)
```

### 8. `AlarmReceiver.java` — Notification Broadcaster
```
Extends BroadcastReceiver — registered in AndroidManifest.xml
onReceive():
  - Extracts medicine name from Intent extras
  - Calls showNotification()
showNotification():
  - Creates NotificationChannel (required Android 8+)
  - Builds notification with BigTextStyle
  - Tapping notification opens UserHomeActivity
  - Uses FLAG_IMMUTABLE for PendingIntent (required Android 12+)
```

---

## 🎨 UI / Theming

| Element             | Color         |
|---------------------|---------------|
| Admin header        | Deep Blue `#1565C0` |
| User header         | Deep Green `#2E7D32` |
| Page background     | Soft Gray `#F0F4F8` |
| Cards               | White with shadow |
| Primary button      | Blue rounded  |
| Save/Take button    | Green rounded |
| EditText            | Light gray with border |

All drawables are XML shapes — no image assets needed.

---

## ⚠️ Important Constraints Followed

| Constraint | How it's handled |
|---|---|
| DatabaseHelper NOT in Manifest | Correct — it's a plain Java class |
| No deprecated code | Used FLAG_IMMUTABLE, NotificationChannel, etc. |
| Null checks everywhere | Cursor null check, list null check, intent null check |
| Empty input prevention | setError() on EditText, Toast for missing time |
| Back press after login | finish() called after startActivity() |
| Alarm failure won't crash | scheduleAlarm() wrapped in try-catch |

---

## 🔔 Notifications Setup (Android 13+)

On Android 13+, `POST_NOTIFICATIONS` permission must be granted at runtime.
Add this to your MainActivity or SplashActivity if targeting API 33+:

```java
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
    if (ContextCompat.checkSelfPermission(this,
            Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {
        ActivityCompat.requestPermissions(this,
            new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
    }
}
```

---

## 💡 Viva Tips

1. **Why SQLite?** Lightweight, built into Android, no internet needed — perfect for offline apps.
2. **Why Singleton for DB?** Prevents multiple DB connections that can cause "database locked" errors.
3. **Why finish() after login?** So pressing Back doesn't return to the login screen.
4. **Why onResume() for loading?** It fires every time the activity becomes visible, including when returning from AddMedicineActivity.
5. **Why FLAG_IMMUTABLE?** Android 12+ requires PendingIntents to explicitly declare mutability for security.
6. **Why setRepeating vs setExact?** setRepeating is simpler for daily alarms; setExact is more precise but needs re-scheduling after each fire.
