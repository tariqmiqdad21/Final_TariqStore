package com.mohnad.tareqstore;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Locale;

public class CheckoutActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        // SQLite & SharedPreferences Initialization
        dbHelper = new DatabaseHelper(this);
        session = new SessionManager(this);

        MaterialToolbar topAppBar = findViewById(R.id.topAppBar);
        topAppBar.setNavigationOnClickListener(v -> finish());

        double total = getIntent().getDoubleExtra("total", 0.0);

        TextInputEditText etName = findViewById(R.id.etName);
        TextInputEditText etPhone = findViewById(R.id.etPhone);
        TextInputEditText etAddress = findViewById(R.id.etAddress);

        if (session != null && !TextUtils.isEmpty(session.getUserName())) {
            etName.setText(session.getUserName());
        }

        TextView tvTotal = findViewById(R.id.tvTotal);
        tvTotal.setText(String.format(Locale.US, "Total: $ %.2f", total));

        MaterialButton btnPlaceOrder = findViewById(R.id.btnPlaceOrder);

        btnPlaceOrder.setOnClickListener(v -> {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";
            String address = etAddress.getText() != null ? etAddress.getText().toString().trim() : "";

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone) || TextUtils.isEmpty(address)) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean isOrderSaved = dbHelper.addOrder(name, phone, address, total);

            FirebaseHelper.saveOrderToFirebase(name, phone, address, total);

            if (isOrderSaved) {
                Toast.makeText(this, "Order saved locally & to Firebase!", Toast.LENGTH_SHORT).show();
            }

            CartRepo.clear();

            Intent i = new Intent(CheckoutActivity.this, SuccessActivity.class);
            i.putExtra("total", total);
            startActivity(i);
            finish();
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }
}
