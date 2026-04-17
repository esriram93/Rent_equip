package com.example.rentequip;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PaymentActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        RadioGroup paymentMethodGroup = findViewById(R.id.payment_method_group);
        final LinearLayout cardDetailsLayout = findViewById(R.id.card_details_layout);
        Button payButton = findViewById(R.id.pay_button);

        paymentMethodGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.credit_card_radio || checkedId == R.id.debit_card_radio) {
                    cardDetailsLayout.setVisibility(View.VISIBLE);
                } else {
                    cardDetailsLayout.setVisibility(View.GONE);
                }
            }
        });

        payButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PaymentActivity.this, TransactionStatusActivity.class);
                // You would typically pass the transaction details to the next activity
                startActivity(intent);
            }
        });
    }
}