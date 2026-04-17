package com.example.rentequip;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

// Necessary Imports for Retrofit and JSON
import com.google.gson.JsonObject;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignUpActivity extends AppCompatActivity {

    private EditText nameEditText, emailEditText, mobileEditText, passwordEditText, reenterPasswordEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        nameEditText = findViewById(R.id.et_name);
        emailEditText = findViewById(R.id.et_email);
        mobileEditText = findViewById(R.id.et_mobile_number);
        passwordEditText = findViewById(R.id.et_password);
        reenterPasswordEditText = findViewById(R.id.et_reenter_password);
        
        Button continueButton = findViewById(R.id.btn_continue);
        TextView loginRedirectButton = findViewById(R.id.btn_login_redirect);
        Button googleSignInButton = findViewById(R.id.btn_google_sign_in);

        continueButton.setOnClickListener(v -> validateAndContinue());

        loginRedirectButton.setOnClickListener(v -> {
            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        googleSignInButton.setOnClickListener(v -> {
            Toast.makeText(SignUpActivity.this, "Continuing as Guest", Toast.LENGTH_SHORT).show();
            
            // Store guest session data in SharedPreferences
            android.content.SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            android.content.SharedPreferences.Editor editor = prefs.edit();
            editor.putString("user_id", "guest_001");
            editor.putString("email", "guest@example.com");
            editor.apply();

            Intent intent = new Intent(SignUpActivity.this, HomeActivity.class);
            startActivity(intent);
            finishAffinity();
        });
    }

    private void validateAndContinue() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String mobile = mobileEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String reenterPassword = reenterPasswordEditText.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || mobile.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(reenterPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        // API Call to register user
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        JsonObject user = new JsonObject();
        user.addProperty("name", name);
        user.addProperty("email", email);
        user.addProperty("phone", mobile);
        user.addProperty("password", password);

        Call<JsonObject> call = apiService.registerUser(user);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    JsonObject jsonObject = response.body();
                    if (jsonObject.has("status") && jsonObject.get("status").getAsString().equals("success")) {
                        Toast.makeText(SignUpActivity.this, "Signup successful! Please log in.", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        String message = jsonObject.has("message") ? jsonObject.get("message").getAsString() : "Signup failed";
                        Toast.makeText(SignUpActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                } else {
                     Toast.makeText(SignUpActivity.this, "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                 Toast.makeText(SignUpActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
