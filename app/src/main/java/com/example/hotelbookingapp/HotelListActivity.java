package com.example.hotelbookingapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.cardview.widget.CardView;


import androidx.appcompat.app.AppCompatActivity;

public class HotelListActivity extends AppCompatActivity {

    CardView btnDeluxe, btnLuxury, btnFamily;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hotel_list);

        // 🔥 VERY IMPORTANT
        btnDeluxe = findViewById(R.id.btnDeluxe);
        btnLuxury = findViewById(R.id.btnLuxury);
        btnFamily = findViewById(R.id.btnFamily);

        btnDeluxe.setOnClickListener(v -> {
            Intent intent = new Intent(this, RoomListActivity.class);
            intent.putExtra("category", "Deluxe Room");
            startActivity(intent);
        });

        btnLuxury.setOnClickListener(v -> {
            Intent intent = new Intent(this, RoomListActivity.class);
            intent.putExtra("category", "Luxury Suite");
            startActivity(intent);
        });

        btnFamily.setOnClickListener(v -> {
            Intent intent = new Intent(this, RoomListActivity.class);
            intent.putExtra("category", "Family Room");
            startActivity(intent);
        });
    }
}
