package com.example.rentequip;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class VerificationActivity extends AppCompatActivity {

    private EditText otpBox1, otpBox2, otpBox3, otpBox4;
    private TextView resendTimer;
    private Button resendButton;
    private ImageButton confirmButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verification);

        otpBox1 = findViewById(R.id.otp_box_1);
        otpBox2 = findViewById(R.id.otp_box_2);
        otpBox3 = findViewById(R.id.otp_box_3);
        otpBox4 = findViewById(R.id.otp_box_4);
        resendTimer = findViewById(R.id.resend_timer);
        resendButton = findViewById(R.id.resend_button);
        confirmButton = findViewById(R.id.confirm_button);

        setupOtpTextWatchers();
        startResendTimer();

        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // For now, just navigate to the next screen
                Intent intent = new Intent(VerificationActivity.this, NewPasswordActivity.class);
                startActivity(intent);
            }
        });

        resendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startResendTimer();
            }
        });
    }

    private void setupOtpTextWatchers() {
        otpBox1.addTextChangedListener(new OtpTextWatcher(otpBox1, otpBox2));
        otpBox2.addTextChangedListener(new OtpTextWatcher(otpBox2, otpBox3));
        otpBox3.addTextChangedListener(new OtpTextWatcher(otpBox3, otpBox4));
        otpBox4.addTextChangedListener(new OtpTextWatcher(otpBox4, null));
    }

    private void startResendTimer() {
        resendButton.setVisibility(View.GONE);
        resendTimer.setVisibility(View.VISIBLE);
        new CountDownTimer(59000, 1000) {
            public void onTick(long millisUntilFinished) {
                resendTimer.setText(String.format(Locale.getDefault(), "Resend In 00:%02d", millisUntilFinished / 1000));
            }

            public void onFinish() {
                resendTimer.setVisibility(View.GONE);
                resendButton.setVisibility(View.VISIBLE);
            }
        }.start();
    }

    private class OtpTextWatcher implements TextWatcher {
        private View currentView;
        private View nextView;

        public OtpTextWatcher(View currentView, View nextView) {
            this.currentView = currentView;
            this.nextView = nextView;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            if (s.length() == 1 && nextView != null) {
                nextView.requestFocus();
            }
        }

        @Override
        public void afterTextChanged(Editable s) {}
    }
}
