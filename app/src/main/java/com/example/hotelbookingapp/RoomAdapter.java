package com.example.hotelbookingapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    Context context;
    List<RoomModel> roomList;

    // 🔥 1. Add Random instance
    Random random = new Random();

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

        holder.txtRoomName.setText(room.getName());
        holder.txtRoomPrice.setText(room.getPrice());
        holder.txtRoomType.setText(room.getType());

        // 🔥 2. GENERATE RANDOM IMAGE NAME
        // Instead of getting the static image from the model, we pick a random one based on category
        String randomImageName = getRandomImageForCategory(room.getType());

        // 🔥 3. LOAD THE IMAGE DYNAMICALLY
        int resId = context.getResources().getIdentifier(randomImageName, "drawable", context.getPackageName());
        if (resId != 0) {
            holder.imgRoom.setImageResource(resId);
        } else {
            holder.imgRoom.setImageResource(R.drawable.hotel1); // Fallback
        }

        holder.itemView.setOnClickListener(v -> {
            try {
                Intent intent;
                String type = room.getType() != null ? room.getType() : "";

                // Check for "Suite" to determine which layout to open
                if (type.toLowerCase().contains("suite")) {
                    intent = new Intent(context, RoomFullDetailsActivity.class);
                    // Pass Suite-specific mock data
                    intent.putExtra("capacity", "4 Guests");
                    intent.putExtra("size", "500 sq.ft");
                    intent.putExtra("bed", "King Size Bed");
                    intent.putExtra("view", "Ocean Front");
                    intent.putExtra("offer", "15% OFF");
                    intent.putExtra("refund", "Fully Refundable");
                    intent.putExtra("ac", "Centralized Climate Control");
                    intent.putExtra("amenities", "Mini-bar, Jacuzzi, Smart TV");
                } else {
                    intent = new Intent(context, RoomDetailsActivity.class);
                }

                // Pass Common Data
                intent.putExtra("roomName", room.getName());
                // Handle "₹" symbol if present in price to avoid double symbols later
                intent.putExtra("price", room.getPrice());
                // Use Name as ID if logic requires it
                intent.putExtra("roomId", room.getName());
                intent.putExtra("type", room.getType());

                // 🔥 4. PASS THE SELECTED RANDOM IMAGE
                // This ensures the details page shows the EXACT same image the user clicked on
                intent.putExtra("imageName", randomImageName);

                context.startActivity(intent);

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(context, "Error opening room: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return roomList != null ? roomList.size() : 0;
    }

    // 🔥 5. HELPER FUNCTION TO PICK RANDOM IMAGES
    private String getRandomImageForCategory(String category) {
        if (category == null) return "hotel1";

        String lowerCat = category.toLowerCase();

        // Ensure you have these image files in your drawable folder!
        // e.g., deluxe1.jpg, deluxe2.jpg, luxury1.jpg...
        if (lowerCat.contains("deluxe")) {
            List<String> images = Arrays.asList("deluxe1", "deluxe2", "deluxe3");
            return images.get(random.nextInt(images.size()));
        } else if (lowerCat.contains("luxury")) {
            List<String> images = Arrays.asList("luxury1", "luxury2", "luxury3");
            return images.get(random.nextInt(images.size()));
        } else if (lowerCat.contains("family")) {
            List<String> images = Arrays.asList("family1", "family2", "family3");
            return images.get(random.nextInt(images.size()));
        } else {
            return "hotel1"; // Default fallback
        }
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