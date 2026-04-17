package com.example.rentequip;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class GoogleSignInActivity extends AppCompatActivity {

    private static final int SIGN_IN_DELAY = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_google_sign_in);

        TextView accountEmail = findViewById(R.id.tv_google_account_email);
        TextView accountName = findViewById(R.id.tv_google_account_name);

        String userEmail = getIntent().getStringExtra("USER_EMAIL");

        if (userEmail != null && !userEmail.isEmpty()) {
            accountEmail.setText(userEmail);
            // You can derive a name from the email or leave it as a default
            String name = userEmail.split("@")[0];
            accountName.setText(name);
        } else {
            accountName.setText("Guest");
            accountEmail.setText("No email provided");
        }

        LinearLayout accountItem = findViewById(R.id.account_item);
        accountItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Store guest session data in SharedPreferences
                android.content.SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                android.content.SharedPreferences.Editor editor = prefs.edit();
                editor.putString("user_id", "guest_001");
                editor.putString("email", userEmail != null ? userEmail : "guest@example.com");
                editor.apply();

                // Simulate a successful sign-in
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        Intent intent = new Intent(GoogleSignInActivity.this, HomeActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                }, SIGN_IN_DELAY);
            }
        });
    }
}
