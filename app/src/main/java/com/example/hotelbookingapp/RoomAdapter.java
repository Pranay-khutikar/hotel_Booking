package com.example.hotelbookingapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    Context context;
    List<RoomModel> roomList;

    public RoomAdapter(Context context, List<RoomModel> roomList) {
        this.context = context;
        this.roomList = roomList;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.room_item, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        RoomModel room = roomList.get(position);

        // Set Basic Data
        holder.txtRoomName.setText(room.getName());
        holder.txtRoomPrice.setText(room.getPrice());
        holder.txtRoomType.setText(room.getType());

        // Dynamic Image Loading
        String imageName = room.getImagePath();
        int resId = context.getResources().getIdentifier(imageName, "drawable", context.getPackageName());
        if (resId != 0) {
            holder.imgRoom.setImageResource(resId);
        } else {
            holder.imgRoom.setImageResource(R.drawable.hotel1); // Fallback image
        }

        // 🔥 CLICK LISTENER FIX 🔥
        holder.itemView.setOnClickListener(v -> {
            Intent intent;

            // Logic: If it's a "Suite", open the Full Details page. Otherwise, open Standard Details.
            // (Ensure your room type in Firebase contains the word "Suite" if you want the full view)
            if (room.getType() != null && room.getType().contains("Suite")) {
                intent = new Intent(context, RoomFullDetailsActivity.class);

                // Pass Extra Features for Suites
                intent.putExtra("capacity", "4 Guests");
                intent.putExtra("size", "500 sq.ft");
                intent.putExtra("bed", "King Size Bed");
                intent.putExtra("view", "Ocean Front");
                intent.putExtra("offer", "15% OFF");
                intent.putExtra("refund", "Fully Refundable");
                intent.putExtra("ac", "Centralized Climate Control");
                intent.putExtra("amenities", "Mini-bar, Jacuzzi, Smart TV");
            } else {
                // For "Deluxe Room" or "Family Room"
                intent = new Intent(context, RoomFullDetailsActivity.class);
            }

            // Pass Common Data needed for Booking
            intent.putExtra("roomName", room.getName());
            intent.putExtra("price", room.getPrice());
            // 🔥 CRITICAL: We pass the Room Name as the ID if the ID is missing
            intent.putExtra("roomId", room.getName());
            intent.putExtra("type", room.getType());
            intent.putExtra("imageName", imageName);

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return roomList != null ? roomList.size() : 0;
    }

    public static class RoomViewHolder extends RecyclerView.ViewHolder {
        ImageView imgRoom;
        TextView txtRoomName, txtRoomPrice, txtRoomType;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            imgRoom = itemView.findViewById(R.id.imgRoom);
            txtRoomName = itemView.findViewById(R.id.txtRoomName);
            txtRoomPrice = itemView.findViewById(R.id.txtRoomPrice);
            txtRoomType = itemView.findViewById(R.id.txtRoomType);
        }
    }
}