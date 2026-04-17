package com.example.rentequip;

import com.google.gson.annotations.SerializedName;

public class Enquiry {

    @SerializedName("id")
    private String id;
    @SerializedName("equipment_name")
    private String equipmentName;
    @SerializedName("quantity")
    private int quantity;
    @SerializedName("shift")
    private String shift;
    @SerializedName("duration")
    private String duration;
    @SerializedName("start_date")
    private String startDate;
    @SerializedName("end_date")
    private String endDate;
    @SerializedName("status")
    private String status;
    @SerializedName("total_amount")
    private double totalAmount;
    @SerializedName("advance_amount")
    private double advanceAmount;

    // Constructor - though may not be needed if using Gson directly
    public Enquiry(String id, String equipmentName, int quantity, String shift, String duration, String startDate, String endDate, String status, double totalAmount, double advanceAmount) {
        this.id = id;
        this.equipmentName = equipmentName;
        this.quantity = quantity;
        this.shift = shift;
        this.duration = duration;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.totalAmount = totalAmount;
        this.advanceAmount = advanceAmount;
    }

    // Getters
    public String getId() { return id; }
    public String getEquipmentName() { return equipmentName; }
    public int getQuantity() { return quantity; }
    public String getShift() { return shift; }
    public String getDuration() { return duration; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
    public String getStatus() { return status; }
    public double getTotalAmount() { return totalAmount; }
    public double getAdvanceAmount() { return advanceAmount; }

    // Setter
    public void setStatus(String status) {
        this.status = status;
    }
}
