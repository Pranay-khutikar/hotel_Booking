package com.example.hotelbookingapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {
    private Context context;
    private List<BookingModel> bookingList;

    public BookingAdapter(Context context, List<BookingModel> bookingList) {
        this.context = context;
        this.bookingList = bookingList;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.booking_item, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        BookingModel model = bookingList.get(position);

        holder.roomName.setText(model.getRoomName());
        holder.price.setText(model.getPrice());
        holder.checkIn.setText(model.getCheckIn());
        holder.checkOut.setText(model.getCheckOut());
        holder.status.setText(model.getStatus());
// Inside onBindViewHolder
        holder.checkIn.setText(model.getCheckIn());
        holder.checkOut.setText(model.getCheckOut());

// If you added IDs for time in booking_item.xml:
// holder.checkInTime.setText(model.getCheckInTime());
// holder.checkOutTime.setText(model.getCheckOutTime());
        // Handle Review Button Click
        holder.btnRateStay.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddReviewActivity.class);
            // Pass the Room ID so the review is saved to the correct room node
            intent.putExtra("roomId", model.getRoomId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() { return bookingList.size(); }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView roomName, price, checkIn, checkOut, status;
        MaterialButton btnRateStay;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            roomName = itemView.findViewById(R.id.bkRoomName);
            price = itemView.findViewById(R.id.bkPrice);
            checkIn = itemView.findViewById(R.id.bkCheckIn);
            checkOut = itemView.findViewById(R.id.bkCheckOut);
            status = itemView.findViewById(R.id.bkStatus);

            btnRateStay = itemView.findViewById(R.id.btnRateStay);
        }
    }
}