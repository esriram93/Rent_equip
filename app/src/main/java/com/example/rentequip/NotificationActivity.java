package com.example.rentequip;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class NotificationActivity extends AppCompatActivity {

    private ListView notificationList;
    private ArrayAdapter<String> adapter;
    private List<String> notifications;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        notificationList = findViewById(R.id.lv_notifications);
        
        // It's better to initialize the list here to avoid NullPointerException
        notifications = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, notifications);
        notificationList.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Get the latest list of notifications
        List<String> latestNotifications = NotificationManager.getInstance().getNotifications();
        
        // Clear the adapter and add the new data
        adapter.clear();
        adapter.addAll(latestNotifications);
        
        // Notify the adapter that the data has changed
        adapter.notifyDataSetChanged();
    }
}
