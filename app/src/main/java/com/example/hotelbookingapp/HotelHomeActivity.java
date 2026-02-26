package com.example.hotelbookingapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import androidx.cardview.widget.CardView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class HotelHomeActivity extends AppCompatActivity {

    CardView btnViewRooms, btnMyBookings, btnContact;
    ImageView btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hotel_home);

        btnViewRooms = findViewById(R.id.btnViewRooms);
        btnMyBookings = findViewById(R.id.btnMyBookings);
        btnContact = findViewById(R.id.btnContact);
        btnLogout = findViewById(R.id.btnLogout);

        btnViewRooms.setOnClickListener(v ->
                startActivity(new Intent(HotelHomeActivity.this, HotelListActivity.class))
        );

        btnMyBookings.setOnClickListener(v ->
                startActivity(new Intent(this, MyBookingsActivity.class))
        );

        btnContact.setOnClickListener(v ->
                startActivity(new Intent(this, ContactActivity.class))
        );

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(HotelHomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        addClickAnimation(btnViewRooms);
        addClickAnimation(btnMyBookings);
        addClickAnimation(btnContact);
        addClickAnimation(btnLogout);
    }

    private void addClickAnimation(View view) {
        view.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(80).start();
                    break;
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1f).scaleY(1f).setDuration(80).start();
                    break;
            }
            return false;
        });
    }
}