package com.mohnad.tareqstore;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    private SessionManager session;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // 1. SharedPreferences (الجلسات)
        session = new SessionManager(this);

        // 2. SQLite (قاعدة البيانات المحلية)
        dbHelper = new DatabaseHelper(this);

        TextInputEditText etName = findViewById(R.id.etName);
        TextInputEditText etEmail = findViewById(R.id.etEmail);
        TextInputEditText etPassword = findViewById(R.id.etPassword);
        MaterialButton btnCreate = findViewById(R.id.btnCreate);
        TextView tvLogin = findViewById(R.id.tvGoLogin);

        btnCreate.setOnClickListener(v -> {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            String pass = etPassword.getText() != null ? etPassword.getText().toString() : "";

            if (TextUtils.isEmpty(name)) {
                etName.setError("Name required");
                etName.requestFocus();
                return;
            }
            if (TextUtils.isEmpty(email)) {
                etEmail.setError("Email required");
                etEmail.requestFocus();
                return;
            }
            if (TextUtils.isEmpty(pass) || pass.length() < 4) {
                etPassword.setError("Password min 4 chars");
                etPassword.requestFocus();
                return;
            }

            // A. حفظ البيانات في SQLite (موضوع SQLite)
            boolean isSavedInDb = dbHelper.addUser(name, email, pass);
            if (!isSavedInDb) {
                Toast.makeText(this, "User email already exists in Database!", Toast.LENGTH_SHORT).show();
            }

            // B. حفظ بيانات الجلسة في SharedPreferences (موضوع SharedPreferences)
            session.saveUser(name, email, pass);
            session.setLoggedIn(true);

            // C. رفع الحساب إلى Firebase (موضوع Firebase)
            FirebaseHelper.saveUserToFirebase(name, email);

            Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show();

            Intent i = new Intent(RegisterActivity.this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            finish();
        });

        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            finish();
        });
    }
}