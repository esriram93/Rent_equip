package com.example.rentequip;

import com.google.gson.annotations.SerializedName;

public class Booking {

    @SerializedName("id")
    private String id;

    @SerializedName("name") // From JOIN equipment
    private String equipmentName;

    @SerializedName("check_in_date")
    private String checkInDate;

    @SerializedName("check_out_date")
    private String checkOutDate;

    @SerializedName("total_amount")
    private String totalAmount;

    @SerializedName("status")
    private String status;

    @SerializedName("image_url")
    private String imageUrl;

    // Getters
    public String getId() {
        return id;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public String getCheckInDate() {
        return checkInDate;
    }

    public String getCheckOutDate() {
        return checkOutDate;
    }

    public String getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}
