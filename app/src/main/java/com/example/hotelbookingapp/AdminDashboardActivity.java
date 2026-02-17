package com.example.hotelbookingapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.cardview.widget.CardView;
import com.google.android.material.button.MaterialButton;
import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    CardView btnViewBookings, btnManageRooms; // 🔥 Added btnManageRooms
    MaterialButton btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Link IDs to the correct types defined in activity_admin_dashboard.xml
        btnViewBookings = findViewById(R.id.btnAdminViewBookings);
        btnManageRooms = findViewById(R.id.btnAdminManageRooms); // 🔥 Added this line
        btnLogout = findViewById(R.id.btnAdminLogout);

        // Open View Reservations
        btnViewBookings.setOnClickListener(v ->
                startActivity(new Intent(this, AdminViewBookingsActivity.class)));

        // 🔥 NEW: Open Add/Manage Rooms Screen
        btnManageRooms.setOnClickListener(v ->
                startActivity(new Intent(this, AdminAddRoomActivity.class)));

        btnLogout.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}