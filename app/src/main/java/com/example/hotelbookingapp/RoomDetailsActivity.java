package com.example.hotelbookingapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class RoomDetailsActivity extends AppCompatActivity {

    private ViewPager2 roomImageSlider;
    private TabLayout sliderIndicator;
    private TextView name, price, type, location, statusText, txtReviewCount;
    private RecyclerView recyclerReviews;
    private MaterialButton btnAction;

    private String roomId, roomName, roomPrice;
    private boolean isBookedByCurrentUser = false;
    private boolean isBookedByOther = false;
    private String currentBookingId = "";

    private DatabaseReference reviewsRef;
    private List<ReviewModel> reviewList;
    private ReviewAdapter reviewAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_details);

        initViews();
        getDataFromIntent();
        setupImageSlider();
        setupReviews();
        checkRoomAvailability();

        btnAction.setOnClickListener(v -> handleButtonClick());
    }

    private void initViews() {
        roomImageSlider = findViewById(R.id.roomImageSlider);
        sliderIndicator = findViewById(R.id.sliderIndicator);
        name = findViewById(R.id.detailName);
        price = findViewById(R.id.detailPrice);
        type = findViewById(R.id.detailType);
        location = findViewById(R.id.detailLocation);
        statusText = findViewById(R.id.txtAvailabilityStatus);

        // Ensure this ID matches the one in your activity_room_details.xml
        txtReviewCount = findViewById(R.id.txtReviewCount);

        recyclerReviews = findViewById(R.id.recyclerReviews);
        btnAction = findViewById(R.id.btnBookNow);
    }

    private void getDataFromIntent() {
        roomId = getIntent().getStringExtra("roomId");
        // Fallback for safety
        if (roomId == null) roomId = getIntent().getStringExtra("name");

        roomName = getIntent().getStringExtra("roomName");
        roomPrice = getIntent().getStringExtra("roomPrice");

        name.setText(roomName);
        price.setText(roomPrice);
        type.setText(getIntent().getStringExtra("type"));
    }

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

        // Fetch dynamic reviews from Firebase based on roomId
        reviewsRef = FirebaseDatabase.getInstance().getReference("Reviews").child(roomId);
        reviewsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reviewList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    ReviewModel review = data.getValue(ReviewModel.class);
                    if (review != null) reviewList.add(review);
                }
                reviewAdapter.notifyDataSetChanged();

                // Update the "See All" or count text dynamically
                if (txtReviewCount != null) {
                    txtReviewCount.setText(reviewList.size() + " Reviews");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void handleButtonClick() {
        if (isBookedByOther) {
            Toast.makeText(this, "Room is currently occupied.", Toast.LENGTH_SHORT).show();
        } else if (isBookedByCurrentUser) {
            cancelBooking();
        } else {
            Intent intent = new Intent(RoomDetailsActivity.this, BookingActivity.class);
            intent.putExtra("roomId", roomId);
            intent.putExtra("roomName", roomName);
            intent.putExtra("roomPrice", roomPrice);
            startActivity(intent);
        }
    }

    private void checkRoomAvailability() {
        DatabaseReference bookingsRef = FirebaseDatabase.getInstance().getReference("Bookings");
        String currentUid = FirebaseAuth.getInstance().getUid();
        if (currentUid == null) return;

        bookingsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                isBookedByCurrentUser = false;
                isBookedByOther = false;

                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    String userKey = userSnapshot.getKey();
                    for (DataSnapshot bookingSnapshot : userSnapshot.getChildren()) {
                        String bRoomName = bookingSnapshot.child("roomName").getValue(String.class);

                        // Match booking to current room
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
        });
    }

    private void updateUI() {
        if (isBookedByOther) {
            statusText.setText("Occupied");
            // Soft Red for badge
            statusText.getBackground().setTint(Color.parseColor("#E57373"));
            btnAction.setText("Room Occupied");
            btnAction.setEnabled(false);
            btnAction.setBackgroundColor(Color.LTGRAY);
        } else if (isBookedByCurrentUser) {
            statusText.setText("Booked by You");
            // Soft Blue for badge
            statusText.getBackground().setTint(Color.parseColor("#64B5F6"));
            btnAction.setText("Cancel Booking");
            btnAction.setEnabled(true);
            btnAction.setBackgroundColor(Color.parseColor("#D32F2F"));
        } else {
            statusText.setText("Available");
            // Soft Teal for badge
            statusText.getBackground().setTint(Color.parseColor("#4DB6AC"));
            btnAction.setText("Book This Room Now");
            btnAction.setEnabled(true);
            btnAction.setBackgroundColor(Color.BLACK);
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
}