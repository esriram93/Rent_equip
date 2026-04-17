package com.example.rentequip;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity {

    private ArrayList<Equipment> equipmentList = new ArrayList<>();
    private EquipmentAdapter equipmentAdapter;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        // Initialize adapter with an empty list
        equipmentAdapter = new EquipmentAdapter(equipmentList, this);
        recyclerView.setAdapter(equipmentAdapter);

        // Fetch data from the API
        fetchEquipment();

        // Button listeners
        Button homeButton = findViewById(R.id.btn_home);
        homeButton.setOnClickListener(v -> recyclerView.setAdapter(equipmentAdapter));

        Button favoritesButton = findViewById(R.id.btn_favorites);
        favoritesButton.setOnClickListener(v -> {
            ArrayList<Equipment> favorites = new ArrayList<>();
            for (Equipment e : equipmentList) {
                if (e.isFavorite()) {
                    favorites.add(e);
                }
            }
            EquipmentAdapter favoriteAdapter = new EquipmentAdapter(favorites, this);
            recyclerView.setAdapter(favoriteAdapter);
        });

        Button ordersButton = findViewById(R.id.btn_orders);
        ordersButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, OrdersActivity.class);
            // In a real app, you'd pass the user's ID to fetch their specific orders
            startActivity(intent);
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                recyclerView.setAdapter(equipmentAdapter);
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
                return true;
            } else if (itemId == R.id.nav_notifications) {
                startActivity(new Intent(HomeActivity.this, NotificationsActivity.class));
                return true;
            }
            return false;
        });

        // Initialize Search Bar
        android.widget.EditText searchBar = findViewById(R.id.search_bar);
        searchBar.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterSearch(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void filterSearch(String text) {
        ArrayList<Equipment> filteredList = new ArrayList<>();
        for (Equipment item : equipmentList) {
            if (item.getName().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        equipmentAdapter.updateList(filteredList);
    }

    private void fetchEquipment() {
        // Debug: Check user session
        android.content.SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String userId = prefs.getString("user_id", "Not Logged In");
        String email = prefs.getString("email", "No Email");
        android.util.Log.d("HomeActivity", "Fetching equipment for User: " + userId + " (" + email + ")");

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        Call<List<Equipment>> call = apiService.getEquipments();

        call.enqueue(new Callback<List<Equipment>>() {
            @Override
            public void onResponse(@NonNull Call<List<Equipment>> call, @NonNull Response<List<Equipment>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    equipmentList.clear();
                    equipmentList.addAll(response.body());
                    equipmentAdapter.notifyDataSetChanged();
                    
                    if (equipmentList.isEmpty()) {
                        Toast.makeText(HomeActivity.this, "No equipment available at the moment", Toast.LENGTH_LONG).show();
                        android.util.Log.w("HomeActivity", "Server returned an empty equipment list.");
                    } else {
                        Toast.makeText(HomeActivity.this, "Loaded " + equipmentList.size() + " items", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "No error body";
                        String msg = "Server Error: " + response.code() + ". " + errorBody;
                        Toast.makeText(HomeActivity.this, msg, Toast.LENGTH_LONG).show();
                        android.util.Log.e("HomeActivity", msg);
                    } catch (Exception e) {
                        Toast.makeText(HomeActivity.this, "Server Error: " + response.code(), Toast.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Equipment>> call, @NonNull Throwable t) {
                String errorMsg = "Network Fail: " + t.getMessage();
                Toast.makeText(HomeActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                android.util.Log.e("HomeActivity", errorMsg, t);
                t.printStackTrace(); 
            }
        });
    }
}
