package com.example.hotelbookingapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class AdminViewBookingsActivity extends AppCompatActivity {
    ListView listView;
    ArrayList<String> bookings;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_view_bookings);

        listView = findViewById(R.id.listViewBookings);
        bookings = new ArrayList<>();

        // Setup adapter
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, bookings);
        listView.setAdapter(adapter);

        loadBookingsFromFirebase();
    }

    private void loadBookingsFromFirebase() {
        // 🔥 FIREBASE: Access the root "Bookings" node to see everyone's data
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Bookings");

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                bookings.clear();

                // First loop: Iterate through all User UIDs
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {

                    // Second loop: Iterate through all bookings for that specific user
                    for (DataSnapshot bookingSnapshot : userSnapshot.getChildren()) {

                        // Extracting data fields
                        String rName = bookingSnapshot.child("roomName").getValue(String.class);
                        String gName = bookingSnapshot.child("guestName").getValue(String.class);
                        String checkIn = bookingSnapshot.child("checkIn").getValue(String.class);
                        String checkOut = bookingSnapshot.child("checkOut").getValue(String.class);
                        String status = bookingSnapshot.child("status").getValue(String.class);

                        // Format the string for the list
                        String display = "Guest: " + gName + "\n" +
                                "Room: " + rName + "\n" +
                                "Stay: " + checkIn + " to " + checkOut + "\n" +
                                "Status: " + status;

                        bookings.add(display);
                    }
                }

                if (bookings.isEmpty()) {
                    bookings.add("No live bookings found in the cloud.");
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AdminViewBookingsActivity.this, "Failed to load: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}