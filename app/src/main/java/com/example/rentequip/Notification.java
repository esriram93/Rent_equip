package com.example.rentequip;

import com.google.gson.annotations.SerializedName;

public class Notification {
    @SerializedName("id")
    private String id;
    
    @SerializedName("title")
    private String title;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("is_read")
    private String isRead;
    
    @SerializedName("created_at")
    private String createdAt;

    public Notification(String title, String message) {
        this.title = title;
        this.message = message;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getId() {
        return id;
    }

    public String getIsRead() {
        return isRead;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}