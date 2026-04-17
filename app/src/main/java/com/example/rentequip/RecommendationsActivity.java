package com.example.rentequip;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class RecommendationsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recommendations);

        RecyclerView recyclerView = findViewById(R.id.rv_recommendations);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Intent intent = getIntent();
        String category = intent.getStringExtra("CATEGORY");
        List<Equipment> allEquipment = (List<Equipment>) intent.getSerializableExtra("ALL_EQUIPMENT");
        String bookedItemName = intent.getStringExtra("BOOKED_EQUIPMENT_NAME");

        ArrayList<Equipment> recommendations = new ArrayList<>();
        if (category != null && allEquipment != null && bookedItemName != null) {
            for (Equipment equipment : allEquipment) {
                // Recommend items in the same category, but not the item that was just booked
                if (category.equals(equipment.getCategory()) && !bookedItemName.equals(equipment.getName())) {
                    recommendations.add(equipment);
                }
            }
        }

        // Correctly pass the context to the adapter
        EquipmentAdapter adapter = new EquipmentAdapter(recommendations, this);
        recyclerView.setAdapter(adapter);

        Button backToHomeButton = findViewById(R.id.btn_back_to_home);
        backToHomeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent homeIntent = new Intent(RecommendationsActivity.this, HomeActivity.class);
                homeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(homeIntent);
                finish();
            }
        });
    }
}
