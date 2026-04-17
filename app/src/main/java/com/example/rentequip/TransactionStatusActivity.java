package com.example.rentequip;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class TransactionStatusActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_status);

        // You would typically get the transaction details from the intent
        TextView transactionIdText = findViewById(R.id.transaction_id_text);
        TextView upiIdText = findViewById(R.id.upi_id_text);

        // Example of how you might display the UPI ID if it exists
        // if (getIntent().hasExtra("upiId")) {
        //     upiIdText.setText("UPI ID: " + getIntent().getStringExtra("upiId"));
        //     upiIdText.setVisibility(View.VISIBLE);
        // }

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(TransactionStatusActivity.this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        }, 3000); // 3-second delay
    }
}