package com.example.rentequip;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Equipment implements Serializable {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("highlights")
    private String highlights;

    @SerializedName("price_per_day")
    private String pricePerDay;

    @SerializedName("image_url")
    private String imageUrl;

    @SerializedName("is_available")
    private String isAvailable; // Use String to safely parse "1" or "0" from PHP

    @SerializedName("category")
    private String category;

    private boolean isFavorite = false;

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getHighlights() { return highlights; }
    public String getPricePerDay() { return pricePerDay; }
    public String getImageUrl() { return imageUrl; }
    public boolean isAvailable() { return "1".equals(isAvailable); } // Convert String "1" to boolean
    public String getCategory() { return category; }
    public boolean isFavorite() { return isFavorite; }

    // Setter
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
}
