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

            // 🔥 FIREBASE: Save booking under User UID
            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Bookings").child(uid);

            HashMap<String, Object> booking = new HashMap<>();
            booking.put("roomName", roomName);
            booking.put("guestName", guestName);
            booking.put("checkIn", checkIn);
            booking.put("checkOut", checkOut);
            booking.put("totalPrice", totalPrice);
            booking.put("status", "Confirmed");

            ref.push().setValue(booking).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Booking Confirmed in Cloud! ✅", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, RoomConfirmationActivity.class);
                    // Pass extras as usual...
                    startActivity(intent);
                    finish();
                }
            });
        });
    }
}