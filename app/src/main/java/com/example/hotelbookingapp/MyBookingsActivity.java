package com.example.hotelbookingapp;

import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class MyBookingsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private BookingAdapter adapter;
    private List<BookingModel> bookingList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        recyclerView = findViewById(R.id.recyclerBookings);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        bookingList = new ArrayList<>();
        adapter = new BookingAdapter(this, bookingList);
        recyclerView.setAdapter(adapter);

        loadBookingsFromFirebase();
    }

    private void loadBookingsFromFirebase() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Bookings").child(uid);

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                bookingList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    // Extracting values ensuring they match your Firebase keys
                    String name = data.child("roomName").getValue(String.class);
                    String checkIn = data.child("checkIn").getValue(String.class);
                    String checkOut = data.child("checkOut").getValue(String.class);
                    String checkInTime = data.child("checkInTime").getValue(String.class);
                    String checkOutTime = data.child("checkOutTime").getValue(String.class);
// Pass these into the BookingModel constructor
                    String price = data.child("totalPrice").getValue(String.class);
                    String status = data.child("status").getValue(String.class);
                    String roomId = data.child("roomId").getValue(String.class);

                    if (name != null) {
                        bookingList.add(new BookingModel(name, price, checkIn, checkOut, status, roomId));
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MyBookingsActivity.this, "Failed to load data", Toast.LENGTH_SHORT).show();
            }
        });
    }
}