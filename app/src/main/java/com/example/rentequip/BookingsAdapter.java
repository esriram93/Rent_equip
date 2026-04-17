package com.example.rentequip;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BookingsAdapter extends RecyclerView.Adapter<BookingsAdapter.ViewHolder> {

    private List<Booking> bookings;

    public BookingsAdapter(List<Booking> bookings) {
        this.bookings = bookings;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Booking booking = bookings.get(position);
        String bookingDetails = "Equipment: " + booking.getEquipmentName() + "\n" +
                "Dates: " + booking.getCheckInDate() + " to " + booking.getCheckOutDate() + "\n" +
                "Total: Rs " + booking.getTotalAmount() + "\n" +
                "Status: " + booking.getStatus().toUpperCase();

        holder.bookingDetails.setText(bookingDetails);
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView bookingDetails;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            bookingDetails = itemView.findViewById(R.id.tv_booking_details);
        }
    }
}
