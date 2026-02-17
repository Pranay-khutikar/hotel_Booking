package com.example.hotelbookingapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class BookingActivity extends AppCompatActivity {

    TextView txtRoomName, txtTotalPrice, txtNights;
    EditText etGuests, etName;
    Button btnCheckIn, btnCheckOut, btnConfirm;

    Calendar checkInCalendar = Calendar.getInstance();
    Calendar checkOutCalendar = Calendar.getInstance();

    String roomName, roomId;
    int pricePerNight = 3000; // Default price

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        // Initialize Views
        txtRoomName = findViewById(R.id.txtRoomName);
        txtTotalPrice = findViewById(R.id.txtTotalPrice);
        txtNights = findViewById(R.id.txtNights);
        etGuests = findViewById(R.id.etGuests);
        etName = findViewById(R.id.etName);
        btnCheckIn = findViewById(R.id.btnCheckIn);
        btnCheckOut = findViewById(R.id.btnCheckOut);
        btnConfirm = findViewById(R.id.btnConfirm);

        // Dynamic Data Retrieval
        roomName = getIntent().getStringExtra("roomName");
        roomId = getIntent().getStringExtra("roomId");

        // 🔥 Dynamic Price Parsing: Convert "₹3000" or "3000" into a clean integer
        String priceString = getIntent().getStringExtra("roomPrice");
        if (priceString != null) {
            try {
                pricePerNight = Integer.parseInt(priceString.replaceAll("[^0-9]", ""));
            } catch (NumberFormatException e) {
                pricePerNight = 3000; // Fallback if parsing fails
            }
        }

        txtRoomName.setText(roomName);

        // Date Pickers
        btnCheckIn.setOnClickListener(v -> showDatePicker(checkInCalendar, btnCheckIn));
        btnCheckOut.setOnClickListener(v -> showDatePicker(checkOutCalendar, btnCheckOut));

        btnConfirm.setOnClickListener(v -> confirmBooking());
    }

    private void showDatePicker(Calendar calendar, Button button) {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    button.setText(sdf.format(calendar.getTime()));
                    calculateNightsAndTotal(); // 🔥 Dynamic Bill Calculation
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMinDate(System.currentTimeMillis());
        dialog.show();
    }

    // 🔥 Dynamic Logic: Calculate Bill based on Duration
    private void calculateNightsAndTotal() {
        long checkInMillis = checkInCalendar.getTimeInMillis();
        long checkOutMillis = checkOutCalendar.getTimeInMillis();

        if (checkOutMillis <= checkInMillis) {
            txtNights.setText("Select a future date");
            txtTotalPrice.setText("Total: ₹0");
            return;
        }

        long diff = checkOutMillis - checkInMillis;
        int nights = (int) (diff / (1000 * 60 * 60 * 24)); // Calculate total nights
        int total = nights * pricePerNight; // Calculate dynamic total

        txtNights.setText("Duration: " + nights + " Night(s)");
        txtTotalPrice.setText("Total Price: ₹" + total);
    }

    private void confirmBooking() {
        String guests = etGuests.getText().toString();
        String guestName = etName.getText().toString();

        if (guestName.isEmpty()) {
            etName.setError("Please enter your name");
            return;
        }

        if (guests.isEmpty()) {
            etGuests.setError("Enter number of guests");
            return;
        }

        // Ensure total is calculated before proceeding
        String currentTotal = txtTotalPrice.getText().toString();
        if (currentTotal.isEmpty() || currentTotal.contains("₹0")) {
            Toast.makeText(this, "Please select valid check-in/out dates", Toast.LENGTH_SHORT).show();
            return;
        }

        String totalPriceValue = currentTotal.replace("Total Price: ₹", "");

        // Pass dynamic data to PaymentActivity
        Intent intent = new Intent(BookingActivity.this, PaymentActivity.class);
        intent.putExtra("roomName", roomName);
        intent.putExtra("roomId", roomId);
        intent.putExtra("guests", guests);
        intent.putExtra("guestName", guestName);
        intent.putExtra("totalPrice", totalPriceValue);
        intent.putExtra("checkIn", btnCheckIn.getText().toString());
        intent.putExtra("checkOut", btnCheckOut.getText().toString());

        startActivity(intent);
    }
}