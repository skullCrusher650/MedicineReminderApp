package com.medicinereminder;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * LoginActivity is the app's entry point.
 *
 * Roles:
 *   Admin → email: "admin", password: "1234"
 *   User  → email: "user",  password: "1234"
 *
 * After successful login the user is directed to the correct dashboard
 * and this activity is finished so Back doesn't return here.
 */
public class LoginActivity extends AppCompatActivity {

    // ── Views ──────────────────────────────────────────────────────────────────
    private EditText    etEmail, etPassword;
    private RadioGroup  rgRole;
    private RadioButton rbAdmin, rbUser;
    private Button      btnLogin;

    // ── Hardcoded credentials (replace with DB/Auth in production) ─────────────
    private static final String ADMIN_EMAIL = "admin";
    private static final String USER_EMAIL  = "user";
    private static final String PASSWORD    = "1234";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Wire up views
        etEmail    = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        rgRole     = findViewById(R.id.rgRole);
        rbAdmin    = findViewById(R.id.rbAdmin);
        rbUser     = findViewById(R.id.rbUser);
        btnLogin   = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleLogin();
            }
        });
    }

    // ── Login Logic ────────────────────────────────────────────────────────────
    private void handleLogin() {
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // ── Validation ─────────────────────────────────────────────────────────
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }
        if (rgRole.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select a role", Toast.LENGTH_SHORT).show();
            return;
        }

        // ── Role detection ─────────────────────────────────────────────────────
        boolean isAdmin = rbAdmin.isChecked();

        // ── Credential check ───────────────────────────────────────────────────
        if (isAdmin) {
            if (email.equals(ADMIN_EMAIL) && password.equals(PASSWORD)) {
                navigateTo(AdminHomeActivity.class);
            } else {
                Toast.makeText(this, "Invalid Admin credentials", Toast.LENGTH_SHORT).show();
            }
        } else {
            if (email.equals(USER_EMAIL) && password.equals(PASSWORD)) {
                navigateTo(UserHomeActivity.class);
            } else {
                Toast.makeText(this, "Invalid User credentials", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /** Navigate to target activity and close LoginActivity so Back can't return. */
    private void navigateTo(Class<?> target) {
        Intent intent = new Intent(LoginActivity.this, target);
        startActivity(intent);
        finish(); // Close login so back-press doesn't return here
    }
}
