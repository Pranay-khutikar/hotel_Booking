package com.example.hotelbookingapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RoomFullDetailsActivity extends AppCompatActivity {

    // Slider & Reviews
    ViewPager2 roomImageSlider;
    TabLayout sliderIndicator;
    RecyclerView recyclerReviews;

    // Text Views
    TextView tvName, tvId, tvCapacity, tvSize, tvBed,
            tvView, tvPrice, tvOffer, tvRefund,
            tvAC, tvAmenities, txtAvailabilityStatus;

    MaterialButton btnBookNow;

    // Data for Logic
    String roomId, roomName, price;
    boolean isBookedByCurrentUser = false;
    boolean isBookedByOther = false;
    String currentBookingId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_full_details);

        // 1. Initialize Views
        roomImageSlider = findViewById(R.id.roomImageSlider);
        sliderIndicator = findViewById(R.id.sliderIndicator);
        recyclerReviews = findViewById(R.id.recyclerReviews);

        tvName = findViewById(R.id.fullName);
        tvId = findViewById(R.id.fullId);
        tvCapacity = findViewById(R.id.fullCapacity);
        tvSize = findViewById(R.id.fullSize);
        tvBed = findViewById(R.id.fullBed);
        tvView = findViewById(R.id.fullView);
        tvPrice = findViewById(R.id.fullPrice);
        tvOffer = findViewById(R.id.fullOffer);
        tvRefund = findViewById(R.id.fullRefund);
        tvAC = findViewById(R.id.fullAC);
        tvAmenities = findViewById(R.id.fullAmenities);
        txtAvailabilityStatus = findViewById(R.id.txtAvailabilityStatus);
        btnBookNow = findViewById(R.id.btnBookNow);

        // 2. Receive Data from Intent
        Intent intent = getIntent();
        roomName = intent.getStringExtra("roomName");
        // Ensure roomId is passed! If null, fallback to using the name as ID.
        roomId = intent.getStringExtra("roomId");
        if (roomId == null) roomId = roomName;

        price = intent.getStringExtra("price");

        // Set static texts
        tvName.setText(roomName);
        tvId.setText("Room ID: " + roomId);
        tvCapacity.setText(intent.getStringExtra("capacity"));
        tvSize.setText(intent.getStringExtra("size"));
        tvBed.setText(intent.getStringExtra("bed"));
        tvView.setText(intent.getStringExtra("view"));
        tvPrice.setText(price);
        tvOffer.setText(intent.getStringExtra("offer"));
        tvRefund.setText("Policy: " + intent.getStringExtra("refund"));
        tvAC.setText("AC Type: " + intent.getStringExtra("ac"));
        tvAmenities.setText("Amenities: " + intent.getStringExtra("amenities"));

        // 3. Setup New Features
        setupImageSlider();
        checkRoomAvailability();
        setupReviews();

        // 4. Button Logic
        btnBookNow.setOnClickListener(v -> {
            if (isBookedByOther) {
                Toast.makeText(this, "Room is currently occupied.", Toast.LENGTH_SHORT).show();
            } else if (isBookedByCurrentUser) {
                cancelBooking();
            } else {
                Intent bookingIntent = new Intent(RoomFullDetailsActivity.this, BookingActivity.class);
                bookingIntent.putExtra("roomName", roomName);
                bookingIntent.putExtra("roomPrice", price);
                bookingIntent.putExtra("roomId", roomId);
                startActivity(bookingIntent);
            }
        });
    }

    private void setupImageSlider() {
        // Mock images for slider (Ideally, pass specific image resources via Intent)
        List<Integer> images = new ArrayList<>();
        images.add(R.drawable.luxury1);
        images.add(R.drawable.deluxe1);
        images.add(R.drawable.family1);
        images.add(R.drawable.hotel1);

        ImageSliderAdapter adapter = new ImageSliderAdapter(this, images);
        roomImageSlider.setAdapter(adapter);

        new TabLayoutMediator(sliderIndicator, roomImageSlider, (tab, position) -> {}).attach();
    }

    private void setupReviews() {
        recyclerReviews.setLayoutManager(new LinearLayoutManager(this));
        List<ReviewModel> reviews = new ArrayList<>();
        reviews.add(new ReviewModel("Michael B.", "5.0", "Absolutely stunning suite."));
        reviews.add(new ReviewModel("Sarah J.", "4.8", "Great view, but room service was slow."));
        reviews.add(new ReviewModel("David R.", "5.0", "Worth every penny for the ocean view!"));

        ReviewAdapter adapter = new ReviewAdapter(this, reviews);
        recyclerReviews.setAdapter(adapter);
    }

    // 🔥 LOGIC TO CHECK IF BOOKED
    private void checkRoomAvailability() {
        DatabaseReference bookingsRef = FirebaseDatabase.getInstance().getReference("Bookings");

        // Safety check for null user
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        String myUid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        bookingsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                isBookedByOther = false;
                isBookedByCurrentUser = false;
                long checkoutTime = 0;

                // Iterate through all Users
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    String userUid = userSnapshot.getKey();

                    // Iterate through bookings for that User
                    for (DataSnapshot booking : userSnapshot.getChildren()) {
                        String bRoomId = booking.child("roomId").getValue(String.class);
                        String bName = booking.child("roomName").getValue(String.class);
                        String bStatus = booking.child("status").getValue(String.class);
                        String bCheckOut = booking.child("checkOut").getValue(String.class);

                        // Match logic: Check ID first, then Name
                        boolean matchesRoom = (bRoomId != null && bRoomId.equals(roomId)) ||
                                (bName != null && bName.equals(roomName));

                        if (matchesRoom && "Confirmed".equals(bStatus)) {
                            // Check date logic
                            if (isDateActive(bCheckOut)) {
                                if (userUid.equals(myUid)) {
                                    isBookedByCurrentUser = true;
                                    currentBookingId = booking.getKey();
                                } else {
                                    isBookedByOther = true;
                                    checkoutTime = parseDate(bCheckOut).getTime();
                                }
                            }
                        }
                    }
                }
                updateUIBasedOnStatus(checkoutTime);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void updateUIBasedOnStatus(long checkoutTimeMs) {
        if (isBookedByCurrentUser) {
            txtAvailabilityStatus.setText("● Booked by You");
            txtAvailabilityStatus.setTextColor(Color.YELLOW);
            txtAvailabilityStatus.setBackgroundColor(Color.parseColor("#33FFFF00"));

            btnBookNow.setText("Cancel Booking");
            btnBookNow.setBackgroundColor(Color.parseColor("#FF5252")); // Red
            btnBookNow.setEnabled(true);

        } else if (isBookedByOther) {
            txtAvailabilityStatus.setText("● Occupied");
            txtAvailabilityStatus.setTextColor(Color.RED);
            txtAvailabilityStatus.setBackgroundColor(Color.parseColor("#33FF0000"));

            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM", Locale.getDefault());
            String dateStr = checkoutTimeMs > 0 ? sdf.format(new Date(checkoutTimeMs)) : "Checkout";

            btnBookNow.setText("Available after " + dateStr);
            btnBookNow.setEnabled(false);
            btnBookNow.setBackgroundColor(Color.GRAY);

        } else {
            txtAvailabilityStatus.setText("● Available Now");
            txtAvailabilityStatus.setTextColor(Color.parseColor("#00FFAA")); // Green
            txtAvailabilityStatus.setBackgroundColor(Color.parseColor("#1A00FFAA"));

            btnBookNow.setText("Reserve Room");
            btnBookNow.setEnabled(true);
            btnBookNow.setBackgroundColor(Color.parseColor("#F5D76E")); // Gold
        }
    }

    private void cancelBooking() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Bookings")
                .child(uid).child(currentBookingId);

        // Update status to Cancelled so history is kept, but room is freed
        ref.child("status").setValue("Cancelled").addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Booking Cancelled. Room is now available.", Toast.LENGTH_SHORT).show();
        });
    }

    // Helper: Check if Checkout Date is in the future
    private boolean isDateActive(String checkoutDateStr) {
        try {
            Date checkout = parseDate(checkoutDateStr);
            return new Date().before(checkout); // Returns true if today < checkout
        } catch (Exception e) { return false; }
    }

    private Date parseDate(String dateStr) {
        try {
            return new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(dateStr);
        } catch (ParseException e) { return new Date(); }
    }
}