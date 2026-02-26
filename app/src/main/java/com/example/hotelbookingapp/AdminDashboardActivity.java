package com.example.hotelbookingapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.cardview.widget.CardView;
import com.google.android.material.button.MaterialButton;
import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    CardView btnViewBookings, btnManageRooms;
    MaterialButton btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        btnViewBookings = findViewById(R.id.btnAdminViewBookings);
        btnManageRooms = findViewById(R.id.btnAdminManageRooms);
        btnLogout = findViewById(R.id.btnAdminLogout);

        btnViewBookings.setOnClickListener(v ->
                startActivity(new Intent(this, AdminViewBookingsActivity.class)));

        btnManageRooms.setOnClickListener(v ->
                startActivity(new Intent(this, AdminAddRoomActivity.class)));

        btnLogout.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}