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
import com.google.firebase.database.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RoomDetailsActivity extends AppCompatActivity {

    ViewPager2 roomImageSlider;
    TabLayout sliderIndicator;
    TextView name, price, type, location, statusText, cancelPolicy;
    RecyclerView recyclerReviews;
    MaterialButton btnAction;

    String roomId, roomName, roomPrice;
    boolean isBookedByCurrentUser = false;
    boolean isBookedByOther = false;
    String currentBookingId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_details);

        // Init Views
        roomImageSlider = findViewById(R.id.roomImageSlider);
        sliderIndicator = findViewById(R.id.sliderIndicator);
        name = findViewById(R.id.detailName);
        price = findViewById(R.id.detailPrice);
        type = findViewById(R.id.detailType);
        location = findViewById(R.id.detailLocation);
        statusText = findViewById(R.id.txtAvailabilityStatus);
        cancelPolicy = findViewById(R.id.txtCancelPolicy);
        recyclerReviews = findViewById(R.id.recyclerReviews);
        btnAction = findViewById(R.id.btnBookNow);

        // Get Data
        roomId = getIntent().getStringExtra("roomId");
        if(roomId == null) roomId = getIntent().getStringExtra("name");
        roomName = getIntent().getStringExtra("roomName");
        roomPrice = getIntent().getStringExtra("price");

        name.setText(roomName);
        price.setText(roomPrice);
        type.setText(getIntent().getStringExtra("type"));

        setupImageSlider();
        checkRoomAvailability();
        setupReviews();

        btnAction.setOnClickListener(v -> {
            if (isBookedByOther) {
                Toast.makeText(this, "Room is occupied.", Toast.LENGTH_SHORT).show();
            } else if (isBookedByCurrentUser) {
                cancelBooking();
            } else {
                Intent intent = new Intent(RoomDetailsActivity.this, BookingActivity.class);
                intent.putExtra("roomId", roomId);
                intent.putExtra("roomName", roomName);
                intent.putExtra("roomPrice", roomPrice);
                startActivity(intent);
            }
        });
    }

    private void setupImageSlider() {
        List<Integer> images = new ArrayList<>();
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
        reviews.add(new ReviewModel("John D.", "4.5", "Clean and comfortable."));
        reviews.add(new ReviewModel("Emily R.", "5.0", "Great service!"));
        ReviewAdapter adapter = new ReviewAdapter(this, reviews);
        recyclerReviews.setAdapter(adapter);
    }

    private void checkRoomAvailability() {
        DatabaseReference bookingsRef = FirebaseDatabase.getInstance().getReference("Bookings");
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        String myUid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        bookingsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                isBookedByOther = false;
                isBookedByCurrentUser = false;
                long checkoutTime = 0;

                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    String userUid = userSnapshot.getKey();
                    for (DataSnapshot booking : userSnapshot.getChildren()) {
                        String bName = booking.child("roomName").getValue(String.class);
                        String bStatus = booking.child("status").getValue(String.class);
                        String bCheckOut = booking.child("checkOut").getValue(String.class);

                        if (roomName != null && roomName.equals(bName) && "Confirmed".equals(bStatus)) {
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
                updateUI(checkoutTime);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private boolean isDateActive(String dateStr) {
        try { return new Date().before(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(dateStr)); }
        catch (Exception e) { return false; }
    }

    private Date parseDate(String dateStr) {
        try { return new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(dateStr); }
        catch (Exception e) { return new Date(); }
    }

    private void updateUI(long time) {
        if (isBookedByCurrentUser) {
            statusText.setText("● Booked by You");
            statusText.setTextColor(Color.YELLOW);
            btnAction.setText("Cancel Booking");
            btnAction.setBackgroundColor(Color.RED);
        } else if (isBookedByOther) {
            statusText.setText("● Occupied");
            statusText.setTextColor(Color.RED);
            btnAction.setText("Occupied");
            btnAction.setEnabled(false);
            btnAction.setBackgroundColor(Color.GRAY);
        } else {
            statusText.setText("● Available");
            statusText.setTextColor(Color.GREEN);
            btnAction.setText("Book Now");
            btnAction.setEnabled(true);
            btnAction.setBackgroundColor(Color.parseColor("#F5D76E"));
        }
    }

    private void cancelBooking() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseDatabase.getInstance().getReference("Bookings").child(uid).child(currentBookingId)
                .child("status").setValue("Cancelled");
        Toast.makeText(this, "Booking Cancelled", Toast.LENGTH_SHORT).show();
    }
}