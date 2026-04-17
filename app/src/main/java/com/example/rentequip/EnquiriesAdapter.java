package com.example.rentequip;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class EnquiriesAdapter extends RecyclerView.Adapter<EnquiriesAdapter.ViewHolder> {

    private List<Enquiry> enquiryList;
    private List<Enquiry> originalList; // To hold the master list

    public EnquiriesAdapter(List<Enquiry> enquiryList) {
        this.enquiryList = enquiryList;
        this.originalList = new ArrayList<>(enquiryList);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_enquiry, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Enquiry enquiry = enquiryList.get(position);

        holder.enquiryId.setText(enquiry.getId());
        holder.equipmentName.setText(enquiry.getEquipmentName());
        holder.quantity.setText(String.valueOf(enquiry.getQuantity()));
        holder.shift.setText(enquiry.getShift());
        holder.duration.setText(enquiry.getDuration());
        holder.startDate.setText(enquiry.getStartDate());
        holder.endDate.setText(enquiry.getEndDate());
        holder.status.setText("Status: " + enquiry.getStatus());

        holder.acceptButton.setOnClickListener(v -> {
            if (enquiry.getStatus().equals("Pending")) {
                enquiry.setStatus("Accepted");
                updateDashboardData(v.getContext(), enquiry);
                notifyItemChanged(position);
                NotificationManager.getInstance().addNotification("Your booking for " + enquiry.getEquipmentName() + " has been Accepted.");
                Toast.makeText(v.getContext(), "Enquiry Accepted", Toast.LENGTH_SHORT).show();
            }
        });

        holder.rejectButton.setOnClickListener(v -> {
            if (enquiry.getStatus().equals("Pending")) {
                enquiry.setStatus("Rejected");
                notifyItemChanged(position);
                NotificationManager.getInstance().addNotification("Your booking for " + enquiry.getEquipmentName() + " has been Rejected.");
                Toast.makeText(v.getContext(), "Enquiry Rejected", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateDashboardData(Context context, Enquiry enquiry) {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        // Update Total Bookings
        int totalBookings = sharedPreferences.getInt("total_bookings", 0);
        editor.putInt("total_bookings", totalBookings + 1);

        // Update Total Revenue
        float totalRevenue = sharedPreferences.getFloat("total_revenue", 0);
        editor.putFloat("total_revenue", totalRevenue + (float) enquiry.getTotalAmount());

        // Update Advance Collected
        float totalAdvance = sharedPreferences.getFloat("total_advance", 0);
        editor.putFloat("total_advance", totalAdvance + (float) enquiry.getAdvanceAmount());

        editor.apply();
    }


    @Override
    public int getItemCount() {
        return enquiryList.size();
    }

    public void updateList(List<Enquiry> newList) {
        enquiryList.clear();
        enquiryList.addAll(newList);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView enquiryId, equipmentName, quantity, shift, duration, startDate, endDate, status;
        Button acceptButton, rejectButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            enquiryId = itemView.findViewById(R.id.tv_enquiry_id);
            equipmentName = itemView.findViewById(R.id.tv_equipment_name);
            quantity = itemView.findViewById(R.id.tv_quantity);
            shift = itemView.findViewById(R.id.tv_shift);
            duration = itemView.findViewById(R.id.tv_duration);
            startDate = itemView.findViewById(R.id.tv_start_date);
            endDate = itemView.findViewById(R.id.tv_end_date);
            status = itemView.findViewById(R.id.tv_status);
            acceptButton = itemView.findViewById(R.id.btn_accept);
            rejectButton = itemView.findViewById(R.id.btn_reject);
        }
    }
}
