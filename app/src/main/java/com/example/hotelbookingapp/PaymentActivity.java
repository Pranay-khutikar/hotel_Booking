package com.example.hotelbookingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;

public class PaymentActivity extends AppCompatActivity {

    TextView txtAmount;
    RadioGroup paymentGroup;
    Button btnPayNow;
    String roomName, roomId, guests, guestName, totalPrice, checkIn, checkOut;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        txtAmount = findViewById(R.id.txtAmount);
        paymentGroup = findViewById(R.id.paymentGroup);
        btnPayNow = findViewById(R.id.btnPayNow);

        // Receive Data
        roomName = getIntent().getStringExtra("roomName");
        roomId = getIntent().getStringExtra("roomId");
        guests = getIntent().getStringExtra("guests");
        guestName = getIntent().getStringExtra("guestName");
        totalPrice = getIntent().getStringExtra("totalPrice");
        checkIn = getIntent().getStringExtra("checkIn");
        checkOut = getIntent().getStringExtra("checkOut");

        if (guestName == null || guestName.isEmpty()) guestName = "Guest";
        txtAmount.setText("₹" + totalPrice);

        btnPayNow.setOnClickListener(v -> {
            int selectedId = paymentGroup.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Please select payment method", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save booking to Firebase
            saveBookingToFirebase();
        });
    }

    private void saveBookingToFirebase() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Bookings").child(uid);

        HashMap<String, Object> booking = new HashMap<>();
        booking.put("roomName", roomName);
        booking.put("roomId", roomId); // Added ID
        booking.put("guestName", guestName);
        booking.put("guests", guests);
        booking.put("checkIn", checkIn);
        booking.put("checkOut", checkOut);
        booking.put("totalPrice", totalPrice);
        booking.put("status", "Confirmed");

        // Generate a unique key for the booking
        String bookingId = ref.push().getKey();

        if (bookingId != null) {
            ref.child(bookingId).setValue(booking).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Payment Successful!", Toast.LENGTH_SHORT).show();

                    // Navigate to Confirmation
                    Intent intent = new Intent(PaymentActivity.this, RoomConfirmationActivity.class);
                    intent.putExtra("roomName", roomName);
                    intent.putExtra("roomId", roomId);
                    intent.putExtra("checkIn", checkIn);
                    intent.putExtra("checkOut", checkOut);
                    intent.putExtra("guests", guests);
                    intent.putExtra("totalPrice", totalPrice);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Booking Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}