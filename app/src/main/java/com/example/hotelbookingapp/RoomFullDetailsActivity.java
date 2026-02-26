package com.example.hotelbookingapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class RoomFullDetailsActivity extends AppCompatActivity {

    private ViewPager2 roomImageSlider;
    private TabLayout sliderIndicator;
    private RecyclerView recyclerReviews;
    private TextView tvName, tvId, tvCapacity, tvSize, tvBed, tvView, tvPrice, tvOffer, tvRefund, tvAC, tvAmenities, txtAvailabilityStatus, txtReviewCount;
    private MaterialButton btnBookNow;

    private String roomId, roomName, price;
    private boolean isBookedByCurrentUser = false;
    private boolean isBookedByOther = false;
    private String currentBookingId = "";

    private DatabaseReference bookingsRef, reviewsRef;
    private ValueEventListener bookingsListener, reviewsListener;
    private List<ReviewModel> reviewList;
    private ReviewAdapter reviewAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_full_details);

        initViews();
        receiveAndSetData();
        setupImageSlider();
        setupReviews();
        checkRoomAvailability();

        btnBookNow.setOnClickListener(v -> handleBookingAction());
    }

    private void initViews() {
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
        tvRefund = findViewById(R.id.fullRefund);
        tvAmenities = findViewById(R.id.fullAmenities);
        txtAvailabilityStatus = findViewById(R.id.txtAvailabilityStatus);
        txtReviewCount = findViewById(R.id.txtReviewCount);
        btnBookNow = findViewById(R.id.btnBookNow);

        // FIXED: These lines must match the IDs added in the XML below
        tvOffer = findViewById(R.id.fullOffer);
        tvAC = findViewById(R.id.fullAC);
    }

    private void receiveAndSetData() {
        Intent intent = getIntent();
        roomName = intent.getStringExtra("roomName");
        roomId = intent.getStringExtra("roomId");
        if (roomId == null) roomId = roomName;
        price = intent.getStringExtra("roomPrice");

        tvName.setText(roomName != null ? roomName : "Luxury Room");
        tvId.setText("Room ID: " + roomId);
        tvCapacity.setText(intent.getStringExtra("capacity"));
        tvSize.setText(intent.getStringExtra("size"));
        tvBed.setText(intent.getStringExtra("bed"));
        tvView.setText(intent.getStringExtra("view"));
        tvPrice.setText(price != null ? price : "Contact for Price");
        tvOffer.setText(intent.getStringExtra("offer"));
        tvRefund.setText("Policy: " + intent.getStringExtra("refund"));
        tvAC.setText("AC: " + intent.getStringExtra("ac"));
        tvAmenities.setText("Amenities: " + intent.getStringExtra("amenities"));
    }

    // ... (Keep your existing setupImageSlider, handleBookingAction, checkRoomAvailability, updateUI, and cancelBooking methods here) ...

    private void setupImageSlider() {
        ImageSliderAdapter adapter = new ImageSliderAdapter(this);
        roomImageSlider.setAdapter(adapter);
        new TabLayoutMediator(sliderIndicator, roomImageSlider, (tab, position) -> {}).attach();
    }

    private void setupReviews() {
        recyclerReviews.setLayoutManager(new LinearLayoutManager(this));
        reviewList = new ArrayList<>();
        reviewAdapter = new ReviewAdapter(this, reviewList);
        recyclerReviews.setAdapter(reviewAdapter);

        reviewsRef = FirebaseDatabase.getInstance().getReference("Reviews").child(roomId);
        reviewsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reviewList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    ReviewModel review = data.getValue(ReviewModel.class);
                    if (review != null) reviewList.add(review);
                }
                reviewAdapter.notifyDataSetChanged();
                if (txtReviewCount != null) {
                    txtReviewCount.setText("(" + reviewList.size() + " Reviews)");
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };
        reviewsRef.addValueEventListener(reviewsListener);
    }

    private void handleBookingAction() {
        if (isBookedByOther) {
            Toast.makeText(this, "Room is currently occupied.", Toast.LENGTH_SHORT).show();
        } else if (isBookedByCurrentUser) {
            cancelBooking();
        } else {
            Intent bookingIntent = new Intent(this, BookingActivity.class);
            bookingIntent.putExtra("roomName", roomName);
            bookingIntent.putExtra("roomPrice", price);
            bookingIntent.putExtra("roomId", roomId);
            startActivity(bookingIntent);
        }
    }

    private void checkRoomAvailability() {
        bookingsRef = FirebaseDatabase.getInstance().getReference("Bookings");
        String currentUid = FirebaseAuth.getInstance().getUid();
        if (currentUid == null) return;

        bookingsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                isBookedByCurrentUser = false;
                isBookedByOther = false;
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    String userKey = userSnapshot.getKey();
                    for (DataSnapshot bookingSnapshot : userSnapshot.getChildren()) {
                        String bRoomName = bookingSnapshot.child("roomName").getValue(String.class);
                        if (bRoomName != null && bRoomName.equals(roomName)) {
                            if (userKey != null && userKey.equals(currentUid)) {
                                isBookedByCurrentUser = true;
                                currentBookingId = bookingSnapshot.getKey();
                            } else {
                                isBookedByOther = true;
                            }
                        }
                    }
                }
                updateUI();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };
        bookingsRef.addValueEventListener(bookingsListener);
    }

    private void updateUI() {
        if (isBookedByOther) {
            txtAvailabilityStatus.setText("Status: Occupied");
            txtAvailabilityStatus.setTextColor(Color.RED);
            btnBookNow.setText("Occupied");
            btnBookNow.setEnabled(false);
            btnBookNow.setBackgroundColor(Color.LTGRAY);
        } else if (isBookedByCurrentUser) {
            txtAvailabilityStatus.setText("Status: Booked by You");
            txtAvailabilityStatus.setTextColor(Color.BLUE);
            btnBookNow.setText("Cancel Booking");
            btnBookNow.setEnabled(true);
            btnBookNow.setBackgroundColor(Color.RED);
        } else {
            txtAvailabilityStatus.setText("Status: Available");
            txtAvailabilityStatus.setTextColor(Color.GREEN);
            btnBookNow.setText("Confirm Luxury Booking");
            btnBookNow.setEnabled(true);
            btnBookNow.setBackgroundColor(ContextCompat.getColor(this, R.color.purple_500));
        }
    }

    private void cancelBooking() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid != null && !currentBookingId.isEmpty()) {
            FirebaseDatabase.getInstance().getReference("Bookings")
                    .child(uid).child(currentBookingId).removeValue()
                    .addOnSuccessListener(aVoid -> Toast.makeText(this, "Booking Cancelled", Toast.LENGTH_SHORT).show());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (bookingsRef != null && bookingsListener != null) bookingsRef.removeEventListener(bookingsListener);
        if (reviewsRef != null && reviewsListener != null) reviewsRef.removeEventListener(reviewsListener);
    }
}