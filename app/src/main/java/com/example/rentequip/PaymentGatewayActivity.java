package com.example.rentequip;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.JsonObject;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class PaymentGatewayActivity extends AppCompatActivity {

    private RadioGroup paymentMethodGroup;
    private LinearLayout cardDetailsLayout;
    private EditText upiIdInput;
    private LinearLayout netBankingLayout;
    private Spinner bankSpinner;
    private LinearLayout walletsLayout;
    private Spinner walletSpinner;
    private Button payButton;

    private double advanceAmount = 0;
    private double totalAmount = 0;
    private String equipmentName, equipmentCategory;
    private ArrayList<Equipment> allEquipment;
    private long checkInDate, checkOutDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_gateway);

        // Get data from BookingActivity
        Intent intent = getIntent();
        advanceAmount = intent.getDoubleExtra("advanceAmount", 0.0);
        totalAmount = intent.getDoubleExtra("TOTAL_AMOUNT", 0.0);
        equipmentName = intent.getStringExtra("EQUIPMENT_NAME");
        equipmentCategory = intent.getStringExtra("CATEGORY");
        allEquipment = (ArrayList<Equipment>) intent.getSerializableExtra("ALL_EQUIPMENT");
        checkInDate = intent.getLongExtra("CHECK_IN_DATE", 0);
        checkOutDate = intent.getLongExtra("CHECK_OUT_DATE", 0);

        // Initialize views
        paymentMethodGroup = findViewById(R.id.payment_method_group);
        cardDetailsLayout = findViewById(R.id.card_details_layout);
        upiIdInput = findViewById(R.id.upi_id_input);
        netBankingLayout = findViewById(R.id.net_banking_layout);
        bankSpinner = findViewById(R.id.bank_spinner);
        walletsLayout = findViewById(R.id.wallets_layout);
        walletSpinner = findViewById(R.id.wallet_spinner);
        payButton = findViewById(R.id.btn_pay);

        payButton.setText(String.format(Locale.getDefault(), "Pay %.2f", advanceAmount));

        // Dummy data for spinners
        setupSpinners();

        paymentMethodGroup.setOnCheckedChangeListener((group, checkedId) -> {
            cardDetailsLayout.setVisibility(View.GONE);
            upiIdInput.setVisibility(View.GONE);
            netBankingLayout.setVisibility(View.GONE);
            walletsLayout.setVisibility(View.GONE);

            if (checkedId == R.id.rb_credit_card || checkedId == R.id.rb_debit_card) {
                cardDetailsLayout.setVisibility(View.VISIBLE);
            } else if (checkedId == R.id.rb_upi) {
                upiIdInput.setVisibility(View.VISIBLE);
            } else if (checkedId == R.id.rb_net_banking) {
                netBankingLayout.setVisibility(View.VISIBLE);
            } else if (checkedId == R.id.rb_wallets) {
                walletsLayout.setVisibility(View.VISIBLE);
            }
        });

        paymentMethodGroup.check(R.id.rb_credit_card);

        payButton.setOnClickListener(v -> {
            processBooking();
        });
    }

    private void processBooking() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userId = prefs.getString("user_id", "");
        
        if (userId.isEmpty()) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }

        payButton.setEnabled(false);
        payButton.setText("Processing...");

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        JsonObject bookingData = new JsonObject();
        bookingData.addProperty("user_id", userId);
        bookingData.addProperty("equipment_id", getIntent().getStringExtra("EQUIPMENT_ID"));
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        bookingData.addProperty("check_in_date", sdf.format(new Date(checkInDate)));
        bookingData.addProperty("check_out_date", sdf.format(new Date(checkOutDate)));
        bookingData.addProperty("advance_amount", advanceAmount);

        apiService.bookEquipment(bookingData).enqueue(new retrofit2.Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull retrofit2.Call<JsonObject> call, @NonNull retrofit2.Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    JsonObject body = response.body();
                    if (body.has("status") && body.get("status").getAsString().equals("success")) {
                        String bookingId = body.has("booking_id") ? body.get("booking_id").getAsString() : "";
                        // Now process payment
                        processPayment(bookingId, userId);
                    } else {
                        payButton.setEnabled(true);
                        payButton.setText("Pay Now");
                        Toast.makeText(PaymentGatewayActivity.this, "Booking failed: " + body.get("message").getAsString(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull retrofit2.Call<JsonObject> call, @NonNull Throwable t) {
                payButton.setEnabled(true);
                payButton.setText("Pay Now");
                Toast.makeText(PaymentGatewayActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void processPayment(String bookingId, String userId) {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        JsonObject paymentData = new JsonObject();
        paymentData.addProperty("booking_id", bookingId);
        paymentData.addProperty("user_id", userId);
        paymentData.addProperty("amount", advanceAmount);
        
        int selectedId = paymentMethodGroup.getCheckedRadioButtonId();
        String method = "UPI";
        if (selectedId == R.id.rb_credit_card) method = "Credit Card";
        else if (selectedId == R.id.rb_debit_card) method = "Debit Card";
        else if (selectedId == R.id.rb_net_banking) method = "Net Banking";
        
        paymentData.addProperty("payment_method", method);

        apiService.processPayment(paymentData).enqueue(new retrofit2.Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull retrofit2.Call<JsonObject> call, @NonNull retrofit2.Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    JsonObject body = response.body();
                    if (body.has("status") && body.get("status").getAsString().equals("success")) {
                        String txnId = body.has("transaction_id") ? body.get("transaction_id").getAsString() : "";
                        
                        Intent successIntent = new Intent(PaymentGatewayActivity.this, TransactionSuccessfulActivity.class);
                        successIntent.putExtra("TRANSACTION_ID", txnId);
                        successIntent.putExtra("TRANSACTION_DATE", new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));
                        successIntent.putExtra("TRANSACTION_TIME", new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date()));
                        successIntent.putExtra("EQUIPMENT_NAME", equipmentName);
                        successIntent.putExtra("CATEGORY", equipmentCategory);
                        successIntent.putExtra("advanceAmount", advanceAmount);
                        successIntent.putExtra("TOTAL_AMOUNT", totalAmount);

                        startActivity(successIntent);
                        finish();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull retrofit2.Call<JsonObject> call, @NonNull Throwable t) {
                Toast.makeText(PaymentGatewayActivity.this, "Payment notification failed, but booking recorded.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupSpinners() {
        List<String> banks = new ArrayList<>();
        banks.add("State Bank of India");
        banks.add("HDFC Bank");
        banks.add("ICICI Bank");
        ArrayAdapter<String> bankAdapter = new ArrayAdapter<>(this, R.layout.custom_spinner_item, banks);
        bankAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        bankSpinner.setAdapter(bankAdapter);

        List<String> wallets = new ArrayList<>();
        wallets.add("Paytm Wallet");
        wallets.add("PhonePe");
        wallets.add("Amazon Pay");
        ArrayAdapter<String> walletAdapter = new ArrayAdapter<>(this, R.layout.custom_spinner_item, wallets);
        walletAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        walletSpinner.setAdapter(walletAdapter);
    }
}
