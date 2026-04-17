package com.example.rentequip;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class TransactionSuccessfulActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_successful);

        TextView transactionDetails = findViewById(R.id.tv_transaction_details);
        TextView equipmentNameTextView = findViewById(R.id.tv_equipment_name);

        Intent intent = getIntent();
        String transactionId = intent.getStringExtra("TRANSACTION_ID");
        String date = intent.getStringExtra("TRANSACTION_DATE");
        String time = intent.getStringExtra("TRANSACTION_TIME");
        String equipmentName = intent.getStringExtra("EQUIPMENT_NAME");
        long checkInDate = intent.getLongExtra("CHECK_IN_DATE", 0);
        long checkOutDate = intent.getLongExtra("CHECK_OUT_DATE", 0);
        double totalAmount = intent.getDoubleExtra("TOTAL_AMOUNT", 0.0);
        double advanceAmount = intent.getDoubleExtra("advanceAmount", 0.0);


        String details = "Transaction ID: " + transactionId + "\nDate: " + date + "\nTime: " + time;
        transactionDetails.setText(details);
        equipmentNameTextView.setText("Request Sent for " + equipmentName);

        // Create and add the new enquiry to the manager (Keep this for UI consistency if needed, or remove)
        addEnquiry(equipmentName, checkInDate, checkOutDate, totalAmount, advanceAmount);
        
        // --- REAL API BOOKING CALL ---
        bookEquipment(checkInDate, checkOutDate, totalAmount, advanceAmount);

        // Navigate back to the home screen after a delay
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent homeIntent = new Intent(TransactionSuccessfulActivity.this, HomeActivity.class);
            homeIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(homeIntent);
            finish();
        }, 3000); // 3-second delay
    }

    private void bookEquipment(long checkInDate, long checkOutDate, double totalAmount, double advanceAmount) {
        // Retrieve User ID from SharedPreferences
        android.content.SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userId = prefs.getString("user_id", null);

        if (userId == null) {
            android.widget.Toast.makeText(this, "Error: User not logged in!", android.widget.Toast.LENGTH_LONG).show();
            return;
        }

        // Retrieve Equipment ID (Assuming name is unique or passed)
        // Note: The previous activity passed "ALL_EQUIPMENT", we can try to find ID from name or 
        // ideally BookingActivity should pass EQUIPMENT_ID.
        // Let's check BookingActivity. currently it passes: EQUIPMENT_NAME, CATEGORY, ALL_EQUIPMENT.
        // It does NOT pass EQUIPMENT_ID. This is a problem.
        // However, let's look at how we can get it. 'allEquipment' is ArrayList<Equipment>.
        // We can search this list for the matching name.
        
        Intent intent = getIntent();
        ArrayList<Equipment> allEquipment = (ArrayList<Equipment>) intent.getSerializableExtra("ALL_EQUIPMENT");
        String equipmentName = intent.getStringExtra("EQUIPMENT_NAME");
        String equipmentId = "";

        if (allEquipment != null && equipmentName != null) {
            for (Equipment e : allEquipment) {
                if (e.getName().equals(equipmentName)) {
                    equipmentId = String.valueOf(e.getId());
                    break;
                }
            }
        }

        if (equipmentId.isEmpty()) {
             android.widget.Toast.makeText(this, "Error: Equipment ID not found!", android.widget.Toast.LENGTH_LONG).show();
             return;
        }

        // Format dates yyyy-MM-dd
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String strCheckIn = sdf.format(new Date(checkInDate));
        String strCheckOut = checkOutDate != 0 ? sdf.format(new Date(checkOutDate)) : strCheckIn;

        // Prepare JSON Body
        com.google.gson.JsonObject bookingDetails = new com.google.gson.JsonObject();
        bookingDetails.addProperty("user_id", userId);
        bookingDetails.addProperty("equipment_id", equipmentId);
        bookingDetails.addProperty("check_in_date", strCheckIn);
        bookingDetails.addProperty("check_out_date", strCheckOut);
        bookingDetails.addProperty("advance_amount", advanceAmount);

        // Call API
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        retrofit2.Call<com.google.gson.JsonObject> call = apiService.bookEquipment(bookingDetails);

        call.enqueue(new retrofit2.Callback<com.google.gson.JsonObject>() {
            @Override
            public void onResponse(retrofit2.Call<com.google.gson.JsonObject> call, retrofit2.Response<com.google.gson.JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.google.gson.JsonObject body = response.body();
                    String status = body.has("status") ? body.get("status").getAsString() : "error";
                    if ("success".equals(status)) {
                        android.widget.Toast.makeText(TransactionSuccessfulActivity.this, "Booking Synced to Server!", android.widget.Toast.LENGTH_SHORT).show();
                    } else {
                        String msg = body.has("message") ? body.get("message").getAsString() : "Sync Failed";
                         android.widget.Toast.makeText(TransactionSuccessfulActivity.this, "Server Error: " + msg, android.widget.Toast.LENGTH_LONG).show();
                    }
                } else {
                     android.widget.Toast.makeText(TransactionSuccessfulActivity.this, "Server Error: Code " + response.code(), android.widget.Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.google.gson.JsonObject> call, Throwable t) {
                 android.widget.Toast.makeText(TransactionSuccessfulActivity.this, "Network Error: " + t.getMessage(), android.widget.Toast.LENGTH_LONG).show();
            }
        });
    }

    private void addEnquiry(String equipmentName, long checkInDate, long checkOutDate, double totalAmount, double advanceAmount) {
        if (checkInDate == 0) return;

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String startDate = sdf.format(new Date(checkInDate));
        String endDate = (checkOutDate == 0) ? startDate : sdf.format(new Date(checkOutDate));

        long diffInMillies = Math.abs(checkOutDate - checkInDate);
        long diffInDays = TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS) + 1;

        String enquiryId = "ENQ_" + (int)(Math.random() * 1000);

        Enquiry newEnquiry = new Enquiry(
                enquiryId,
                equipmentName,
                1, // Default quantity
                "Single", // Default shift
                diffInDays + " Days",
                startDate,
                endDate,
                "Pending",
                totalAmount,
                advanceAmount
        );

        EnquiryManager.getInstance().addEnquiry(newEnquiry);
    }
}
