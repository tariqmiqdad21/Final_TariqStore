package com.mohnad.tareqstore;

import android.util.Log;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;


public class FirebaseHelper {

    private static final String TAG = "FirebaseHelper";

    public static void saveUserToFirebase(String name, String email) {
        try {

            DatabaseReference mDatabase = FirebaseDatabase.getInstance().getReference("users");
            String userId = mDatabase.push().getKey();

            Map<String, Object> userMap = new HashMap<>();
            userMap.put("name", name);
            userMap.put("email", email);

            if (userId != null) {
                mDatabase.child(userId).setValue(userMap);
            }

            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").add(userMap);

            Log.d(TAG, "User saved to Firebase successfully");
        } catch (Exception e) {
            Log.e(TAG, "Firebase not configured or offline: " + e.getMessage());
        }
    }

    public static void saveOrderToFirebase(String name, String phone, String address, double total) {
        try {
            Map<String, Object> orderMap = new HashMap<>();
            orderMap.put("customer_name", name);
            orderMap.put("phone", phone);
            orderMap.put("address", address);
            orderMap.put("total", total);
            orderMap.put("timestamp", System.currentTimeMillis());

            // Realtime Database
            DatabaseReference mDatabase = FirebaseDatabase.getInstance().getReference("orders");
            mDatabase.push().setValue(orderMap);

            // Firestore
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("orders").add(orderMap);

            Log.d(TAG, "Order saved to Firebase successfully");
        } catch (Exception e) {
            Log.e(TAG, "Firebase operation skipped/failed: " + e.getMessage());
        }
    }
}
