package com.example.hotelbookingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class HotelListActivity extends AppCompatActivity {

    private CardView btnDeluxe, btnLuxury, btnFamily;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hotel_list);

        btnDeluxe = findViewById(R.id.btnDeluxe);
        btnLuxury = findViewById(R.id.btnLuxury);
        btnFamily = findViewById(R.id.btnFamily);

        // Strings must match your Firebase 'type' values EXACTLY
        btnDeluxe.setOnClickListener(v -> openRoomList("Deluxe Room"));
        btnLuxury.setOnClickListener(v -> openRoomList("Luxury Suite"));
        btnFamily.setOnClickListener(v -> openRoomList("Family Room"));
    }

    private void openRoomList(String category) {
        Intent intent = new Intent(this, RoomListActivity.class);
        intent.putExtra("category", category);
        startActivity(intent);
    }
}