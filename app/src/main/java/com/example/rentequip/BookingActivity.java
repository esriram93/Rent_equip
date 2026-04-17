package com.example.rentequip;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class BookingActivity extends AppCompatActivity {

    private EditText userName, userPhone;
    private CalendarView calendarView;
    private Button confirmBookingButton, payNowButton, cancelButton;
    private TextView checkInSummary, checkOutSummary, durationSummary, rateSummary, totalSummary, advanceSummary;

    private long checkInDate = 0;
    private long checkOutDate = 0;
    private double dailyRate = 0;
    private double totalAmount = 0;
    private double advanceAmount = 0;
    private String equipmentId, equipmentName, equipmentCategory;
    private ArrayList<Equipment> allEquipment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        // Get data from previous activity
        Intent intent = getIntent();
        equipmentId = intent.getStringExtra("EQUIPMENT_ID");
        equipmentName = intent.getStringExtra("EQUIPMENT_NAME");
        equipmentCategory = intent.getStringExtra("EQUIPMENT_CATEGORY");
        allEquipment = (ArrayList<Equipment>) intent.getSerializableExtra("ALL_EQUIPMENT");
        String priceString = intent.getStringExtra("EQUIPMENT_PRICE");
        if (priceString != null) {
            try {
                dailyRate = Double.parseDouble(priceString.replaceAll("[^\\d.]", ""));
            } catch (NumberFormatException e) {
                dailyRate = 0;
            }
        }

        // Initialize views
        userName = findViewById(R.id.et_user_name);
        userPhone = findViewById(R.id.et_user_phone);
        calendarView = findViewById(R.id.calendar_view);
        confirmBookingButton = findViewById(R.id.btn_confirm_booking);
        cancelButton = findViewById(R.id.btn_cancel);
        checkInSummary = findViewById(R.id.check_in_summary);
        checkOutSummary = findViewById(R.id.check_out_summary);
        durationSummary = findViewById(R.id.duration_summary);
        rateSummary = findViewById(R.id.rate_summary);
        totalSummary = findViewById(R.id.total_summary);
        advanceSummary = findViewById(R.id.advance_summary);
        payNowButton = findViewById(R.id.pay_now_button);

        final Calendar calendar = Calendar.getInstance();

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            // Set Check-in Date
            if (checkInDate == 0 || checkOutDate != 0) {
                calendar.set(year, month, dayOfMonth);
                checkInDate = calendar.getTimeInMillis();
                checkOutDate = 0; // Reset check-out date
                Toast.makeText(BookingActivity.this, "Check-in date selected. Select check-out date.", Toast.LENGTH_SHORT).show();
            } else { // Set Check-out Date
                calendar.set(year, month, dayOfMonth);
                long selectedMillis = calendar.getTimeInMillis();
                if (selectedMillis > checkInDate) {
                    checkOutDate = selectedMillis;
                    Toast.makeText(BookingActivity.this, "Check-out date selected. Press Confirm Booking.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(BookingActivity.this, "Check-out date must be after check-in date.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        confirmBookingButton.setOnClickListener(v -> {
            if (userName.getText().toString().isEmpty()) {
                Toast.makeText(BookingActivity.this, "Please enter your name", Toast.LENGTH_SHORT).show();
                return;
            }
            if (userPhone.getText().toString().isEmpty()) {
                Toast.makeText(BookingActivity.this, "Please enter your phone number", Toast.LENGTH_SHORT).show();
                return;
            }
            if (checkInDate == 0 || checkOutDate == 0) {
                Toast.makeText(BookingActivity.this, "Please select a check-in and check-out date", Toast.LENGTH_SHORT).show();
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            checkInSummary.setText("Check in: " + sdf.format(new Date(checkInDate)));
            checkOutSummary.setText("Check out: " + sdf.format(new Date(checkOutDate)));

            long diffInMillies = Math.abs(checkOutDate - checkInDate);
            long diffInDays = TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS) + 1; // Include start and end day

            durationSummary.setText("Duration: " + diffInDays + " days");
            rateSummary.setText(String.format(Locale.getDefault(), "Rate: Rs %.2f/day", dailyRate));

            totalAmount = diffInDays * dailyRate;
            advanceAmount = totalAmount * 0.5;

            totalSummary.setText(String.format(Locale.getDefault(), "Total: Rs %.2f", totalAmount));
            advanceSummary.setText(String.format(Locale.getDefault(), "Advance (50%%): Rs %.2f", advanceAmount));
        });

        cancelButton.setOnClickListener(v -> finish());

        payNowButton.setOnClickListener(v -> {
            if(totalAmount == 0) {
                Toast.makeText(BookingActivity.this, "Please confirm your booking first.", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent paymentIntent = new Intent(BookingActivity.this, PaymentGatewayActivity.class);
            paymentIntent.putExtra("EQUIPMENT_ID", equipmentId);
            paymentIntent.putExtra("advanceAmount", advanceAmount);
            paymentIntent.putExtra("TOTAL_AMOUNT", totalAmount);
            paymentIntent.putExtra("EQUIPMENT_NAME", equipmentName);
            paymentIntent.putExtra("CHECK_IN_DATE", checkInDate);
            paymentIntent.putExtra("CHECK_OUT_DATE", checkOutDate);
            paymentIntent.putExtra("CATEGORY", equipmentCategory);
            paymentIntent.putExtra("ALL_EQUIPMENT", (Serializable) allEquipment);
            paymentIntent.putExtra("USER_NAME", userName.getText().toString());
            paymentIntent.putExtra("USER_PHONE", userPhone.getText().toString());
            startActivity(paymentIntent);
        });
    }
}
