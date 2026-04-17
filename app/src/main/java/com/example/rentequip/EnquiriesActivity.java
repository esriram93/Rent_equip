package com.example.rentequip;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class EnquiriesActivity extends AppCompatActivity {

    private EnquiriesAdapter adapter;
    private List<Enquiry> allEnquiries;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enquiries);

        RecyclerView recyclerView = findViewById(R.id.rv_enquiries);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        allEnquiries = EnquiryManager.getInstance().getEnquiries();
        adapter = new EnquiriesAdapter(new ArrayList<>(allEnquiries));
        recyclerView.setAdapter(adapter);

        ChipGroup chipGroup = findViewById(R.id.chip_group_filters);
        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chip_all) {
                adapter.updateList(allEnquiries);
            } else if (checkedId == R.id.chip_pending) {
                filterEnquiries("Pending");
            } else if (checkedId == R.id.chip_accepted) {
                filterEnquiries("Accepted");
            } else if (checkedId == R.id.chip_rejected) {
                filterEnquiries("Rejected");
            }
        });
    }

    private void filterEnquiries(String status) {
        List<Enquiry> filteredList = allEnquiries.stream()
                .filter(e -> e.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
        adapter.updateList(filteredList);
    }
}
