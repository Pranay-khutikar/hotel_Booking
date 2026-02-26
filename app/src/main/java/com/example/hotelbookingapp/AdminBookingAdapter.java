package com.example.hotelbookingapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AdminBookingAdapter extends RecyclerView.Adapter<AdminBookingAdapter.AdminViewHolder> {

    private Context context;
    private List<BookingModel> list;

    public AdminBookingAdapter(Context context, List<BookingModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public AdminViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Reuse your beautiful booking_item XML
        View view = LayoutInflater.from(context).inflate(R.layout.booking_item, parent, false);
        return new AdminViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminViewHolder holder, int position) {
        BookingModel model = list.get(position);

        holder.roomName.setText(model.getRoomName());
        holder.price.setText(model.getPrice());
        holder.checkIn.setText(model.getCheckIn());
        holder.checkOut.setText(model.getCheckOut());
        holder.status.setText(model.getStatus());

        // Admin usually doesn't need to "Rate Stay", so we hide that button
        if (holder.btnRate != null) {
            holder.btnRate.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class AdminViewHolder extends RecyclerView.ViewHolder {
        TextView roomName, price, checkIn, checkOut, status;
        View btnRate;

        public AdminViewHolder(@NonNull View itemView) {
            super(itemView);
            roomName = itemView.findViewById(R.id.bkRoomName);
            price = itemView.findViewById(R.id.bkPrice);
            checkIn = itemView.findViewById(R.id.bkCheckIn);
            checkOut = itemView.findViewById(R.id.bkCheckOut);
            status = itemView.findViewById(R.id.bkStatus);
            btnRate = itemView.findViewById(R.id.btnRateStay);
        }
    }
}