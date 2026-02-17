package com.example.hotelbookingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class RoomConfirmationActivity extends AppCompatActivity {

    // Define all the TextViews from your XML layout
    TextView txtMessage, txtDetails, txtRoomName, txtCheckIn, txtCheckOut, txtGuests, txtTotalPrice;
    Button btnHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_confirmation);

        // 1. Initialize Views (Match IDs with activity_room_confirmation.xml)
        txtMessage = findViewById(R.id.txtMessage);
        txtDetails = findViewById(R.id.txtDetails);

        // 🔥 These were missing in your previous code!
        txtRoomName = findViewById(R.id.txtRoomName);
        txtCheckIn = findViewById(R.id.txtCheckIn);
        txtCheckOut = findViewById(R.id.txtCheckOut);
        txtGuests = findViewById(R.id.txtGuests);
        txtTotalPrice = findViewById(R.id.txtTotalPrice);

        btnHome = findViewById(R.id.btnHome);

        // 2. Receive Data from PaymentActivity
        String roomName = getIntent().getStringExtra("roomName");
        String roomId = getIntent().getStringExtra("roomId");
        String checkIn = getIntent().getStringExtra("checkIn");
        String checkOut = getIntent().getStringExtra("checkOut");
        String guests = getIntent().getStringExtra("guests");
        String totalPrice = getIntent().getStringExtra("totalPrice");

        // 3. Set Data to Views

        // Set the simple summary text
        txtDetails.setText("Booking ID: " + System.currentTimeMillis() + "\nRef: " + roomId);

        // 🔥 Set the detailed CardView data dynamically
        if (roomName != null) txtRoomName.setText(roomName);
        if (checkIn != null) txtCheckIn.setText(checkIn);
        if (checkOut != null) txtCheckOut.setText(checkOut);
        if (guests != null) txtGuests.setText(guests + " Guests");

        // 🔥 FIX: Update the large Total Price text (was static ₹13,500)
        if (totalPrice != null) {
            txtTotalPrice.setText("₹" + totalPrice);
        } else {
            txtTotalPrice.setText("Paid");
        }

        // 4. Home Button Logic
        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(RoomConfirmationActivity.this, HotelHomeActivity.class);
            // Clear back stack so user can't go back to confirmation page
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}