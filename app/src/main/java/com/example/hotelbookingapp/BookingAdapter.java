package com.example.hotelbookingapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    Context context;
    List<BookingModel> list;

    public BookingAdapter(Context context, List<BookingModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.booking_item, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        BookingModel model = list.get(position);

        holder.roomName.setText(model.getRoomName());
        holder.price.setText("₹" + model.getPrice());
        holder.checkIn.setText("In: " + model.getCheckIn());
        holder.checkOut.setText("Out: " + model.getCheckOut());
        holder.status.setText("• " + model.getStatus());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView roomName, price, checkIn, checkOut, status;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            roomName = itemView.findViewById(R.id.bkRoomName);
            price = itemView.findViewById(R.id.bkPrice);
            checkIn = itemView.findViewById(R.id.bkCheckIn);
            checkOut = itemView.findViewById(R.id.bkCheckOut);
            status = itemView.findViewById(R.id.bkStatus);
        }
    }
}