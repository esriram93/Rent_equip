package com.example.rentequip;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.gson.JsonObject;

import java.io.Serializable;
import java.util.List;

public class EquipmentAdapter extends RecyclerView.Adapter<EquipmentAdapter.ViewHolder> {

    private List<Equipment> equipmentList;
    private Context context;

    public EquipmentAdapter(List<Equipment> equipmentList, Context context) {
        this.equipmentList = equipmentList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_equipment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Equipment equipment = equipmentList.get(position);

        holder.equipmentName.setText(equipment.getName());
        holder.equipmentDescription.setText(equipment.getDescription());
        holder.equipmentPrice.setText(equipment.getPricePerDay());

        // Use Glide to load image from URL
        Glide.with(holder.itemView.getContext())
                .load(equipment.getImageUrl()) // The BASE_URL for images needs to be configured
                .placeholder(R.drawable.ic_crane) // A default placeholder
                .error(R.drawable.ic_crane) // An error placeholder
                .into(holder.equipmentImage);

        // Set highlights
        if (equipment.getHighlights() != null && !equipment.getHighlights().isEmpty()) {
            holder.equipmentHighlights.setText(equipment.getHighlights());
            holder.equipmentHighlights.setVisibility(View.VISIBLE);
        } else {
            holder.equipmentHighlights.setVisibility(View.GONE);
        }

        // Set availability status and color
        if (equipment.isAvailable()) {
            holder.availabilityStatus.setText("Available");
            holder.availabilityStatus.setBackgroundResource(R.drawable.status_background_available);
            holder.bookNowButton.setEnabled(true);
            holder.bookNowButton.setOnClickListener(v -> {
                Intent intent = new Intent(context, BookingActivity.class);
                intent.putExtra("EQUIPMENT_ID", equipment.getId());
                intent.putExtra("EQUIPMENT_NAME", equipment.getName());
                intent.putExtra("EQUIPMENT_PRICE", equipment.getPricePerDay());
                intent.putExtra("EQUIPMENT_CATEGORY", equipment.getCategory());
                context.startActivity(intent);
            });
        } else {
            holder.availabilityStatus.setText("Not Available");
            holder.availabilityStatus.setBackgroundResource(R.drawable.status_background_unavailable);
            holder.bookNowButton.setEnabled(false);
            holder.bookNowButton.setOnClickListener(null);
        }

        // Set favorite icon state
        if (equipment.isFavorite()) {
            holder.favoriteIcon.setImageResource(R.drawable.ic_favorite_filled);
        } else {
            holder.favoriteIcon.setImageResource(R.drawable.ic_favorite_border);
        }

        holder.favoriteIcon.setOnClickListener(v -> {
            boolean newFavoriteStatus = !equipment.isFavorite();
            equipment.setFavorite(newFavoriteStatus);
            notifyItemChanged(position);

            // Make API call to toggle_favorite.php
            SharedPreferences prefs = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
            String userId = prefs.getString("user_id", "");
            
            if (!userId.isEmpty()) {
                ApiService apiService = ApiClient.getClient().create(ApiService.class);
                JsonObject body = new JsonObject();
                body.addProperty("user_id", userId);
                body.addProperty("equipment_id", equipment.getId());

                apiService.toggleFavorite(body).enqueue(new retrofit2.Callback<JsonObject>() {
                    @Override
                    public void onResponse(@NonNull retrofit2.Call<JsonObject> call, @NonNull retrofit2.Response<JsonObject> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            // Success
                        } else {
                            // Revert on failure
                            equipment.setFavorite(!newFavoriteStatus);
                            notifyItemChanged(position);
                            Toast.makeText(context, "Failed to update favorite", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull retrofit2.Call<JsonObject> call, @NonNull Throwable t) {
                        // Revert on failure
                        equipment.setFavorite(!newFavoriteStatus);
                        notifyItemChanged(position);
                        Toast.makeText(context, "Network error", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    @Override
    public int getItemCount() {
        return equipmentList.size();
    }

    public void updateList(List<Equipment> newList) {
        this.equipmentList = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView equipmentImage, favoriteIcon;
        TextView equipmentName, equipmentDescription, equipmentPrice, availabilityStatus, equipmentHighlights;
        Button bookNowButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            equipmentImage = itemView.findViewById(R.id.equipment_image);
            favoriteIcon = itemView.findViewById(R.id.favorite_icon);
            equipmentName = itemView.findViewById(R.id.equipment_name);
            equipmentDescription = itemView.findViewById(R.id.equipment_description);
            equipmentHighlights = itemView.findViewById(R.id.equipment_highlights);
            equipmentPrice = itemView.findViewById(R.id.equipment_price);
            availabilityStatus = itemView.findViewById(R.id.availability_status);
            bookNowButton = itemView.findViewById(R.id.book_now_button);
        }
    }
}
