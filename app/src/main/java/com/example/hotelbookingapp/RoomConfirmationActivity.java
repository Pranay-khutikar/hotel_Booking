package com.example.hotelbookingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class RoomConfirmationActivity extends AppCompatActivity {

    TextView txtDetails, txtRoomName, txtCheckIn, txtCheckOut, txtGuests, txtTotalPrice;
    Button btnHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_confirmation);

        txtDetails = findViewById(R.id.txtDetails);
        txtRoomName = findViewById(R.id.txtRoomName);
        txtCheckIn = findViewById(R.id.txtCheckIn);
        txtCheckOut = findViewById(R.id.txtCheckOut);
        txtGuests = findViewById(R.id.txtGuests);
        txtTotalPrice = findViewById(R.id.txtTotalPrice);
        btnHome = findViewById(R.id.btnHome);

        // Receive Data
        String roomName = getIntent().getStringExtra("roomName");
        String roomId = getIntent().getStringExtra("roomId");
        String checkIn = getIntent().getStringExtra("checkIn");
        String checkOut = getIntent().getStringExtra("checkOut");
        String guests = getIntent().getStringExtra("guests");
        String totalPrice = getIntent().getStringExtra("totalPrice");

        // Set Data
        txtDetails.setText("Booking Reference: " + (roomId != null ? roomId : "N/A"));

        if (roomName != null) txtRoomName.setText(roomName);
        if (checkIn != null) txtCheckIn.setText(checkIn);
        if (checkOut != null) txtCheckOut.setText(checkOut);
        if (guests != null) txtGuests.setText(guests + " Guests");

        if (totalPrice != null) {
            txtTotalPrice.setText("₹" + totalPrice);
        } else {
            txtTotalPrice.setText("Paid");
        }

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(RoomConfirmationActivity.this, HotelHomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}