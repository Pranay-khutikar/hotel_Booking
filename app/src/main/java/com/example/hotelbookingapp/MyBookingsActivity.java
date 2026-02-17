package com.example.hotelbookingapp;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MyBookingsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    BookingAdapter adapter;
    List<BookingModel> bookingList;
    TextView txtEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        recyclerView = findViewById(R.id.recyclerBookings);
        // Ensure you have a TextView with this ID in activity_my_bookings.xml to show when empty
        // txtEmptyState = findViewById(R.id.txtEmptyState);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        bookingList = new ArrayList<>();

        // Initialize adapter with empty list first
        adapter = new BookingAdapter(this, bookingList);
        recyclerView.setAdapter(adapter);

        loadBookingsFromFirebase();
    }

    private void loadBookingsFromFirebase() {
        // 1. Get the current logged-in user's unique ID (UID)
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // 2. Point to the "Bookings" node in the cloud for this specific user
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Bookings").child(uid);

        // 3. Listen for data changes in real-time
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                bookingList.clear();

                for (DataSnapshot data : snapshot.getChildren()) {
                    // Extract data from Firebase keys
                    String name = data.child("roomName").getValue(String.class);
                    String checkIn = data.child("checkIn").getValue(String.class);
                    String checkOut = data.child("checkOut").getValue(String.class);
                    String price = data.child("totalPrice").getValue(String.class);
                    String status = data.child("status").getValue(String.class);

                    // Create model and add to list
                    if (name != null) {
                        bookingList.add(new BookingModel(name, price, checkIn, checkOut, status));
                    }
                }

                // Update UI
                adapter.notifyDataSetChanged();

                if (bookingList.isEmpty()) {
                    Toast.makeText(MyBookingsActivity.this, "No bookings found yet.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MyBookingsActivity.this, "Failed to load bookings: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}