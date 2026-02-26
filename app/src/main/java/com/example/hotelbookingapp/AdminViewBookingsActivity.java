package com.example.hotelbookingapp;

import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class AdminViewBookingsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AdminBookingAdapter adapter;
    private List<BookingModel> bookingList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_view_bookings);

        // Link to the RecyclerView in your XML
        recyclerView = findViewById(R.id.recyclerViewAdmin);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        bookingList = new ArrayList<>();
        adapter = new AdminBookingAdapter(this, bookingList);
        recyclerView.setAdapter(adapter);

        loadBookingsFromFirebase();
    }

    private void loadBookingsFromFirebase() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Bookings");

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                bookingList.clear();

                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    for (DataSnapshot data : userSnapshot.getChildren()) {

                        // Using your existing BookingModel structure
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
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AdminViewBookingsActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}