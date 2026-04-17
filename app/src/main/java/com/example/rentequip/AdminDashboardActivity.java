package com.example.rentequip;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.Locale;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView totalBookingsCount, activeBookingsCount, totalRevenueAmount, advanceCollectedAmount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        totalBookingsCount = findViewById(R.id.tv_total_bookings_count);
        activeBookingsCount = findViewById(R.id.tv_active_bookings_count);
        totalRevenueAmount = findViewById(R.id.tv_total_revenue_amount);
        advanceCollectedAmount = findViewById(R.id.tv_advance_collected_amount);

        TextView logoutButton = findViewById(R.id.btn_admin_logout);
        logoutButton.setOnClickListener(v -> showExitDialog());

        CardView enquiriesCard = findViewById(R.id.enquiries_card);
        enquiriesCard.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, EnquiriesActivity.class);
            startActivity(intent);
        });

        loadDashboardData();
    }

    private void loadDashboardData() {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);

        int totalBookings = sharedPreferences.getInt("total_bookings", 0);
        float totalRevenue = sharedPreferences.getFloat("total_revenue", 0);
        float totalAdvance = sharedPreferences.getFloat("total_advance", 0);

        totalBookingsCount.setText(String.valueOf(totalBookings));
        // For now, we will set active bookings to the same as total bookings
        activeBookingsCount.setText(String.valueOf(totalBookings)); 
        totalRevenueAmount.setText(String.format(Locale.getDefault(), "Rs-%.2f", totalRevenue));
        advanceCollectedAmount.setText(String.format(Locale.getDefault(), "Rs-%.2f", totalAdvance));
    }

    private void showExitDialog() {
        final Dialog dialog = new Dialog(AdminDashboardActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_exit_confirmation);
        dialog.setCancelable(true);

        Button yesButton = dialog.findViewById(R.id.btn_yes);
        Button noButton = dialog.findViewById(R.id.btn_no);

        yesButton.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(AdminDashboardActivity.this, AdminLoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        noButton.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }
}
