package com.example.hotelbookingapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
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

    // Calendars to store exact Date + Time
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

        // Dynamic Price Parsing
        String priceString = getIntent().getStringExtra("roomPrice");
        if (priceString != null) {
            try {
                pricePerNight = Integer.parseInt(priceString.replaceAll("[^0-9]", ""));
            } catch (NumberFormatException e) {
                pricePerNight = 3000;
            }
        }

        txtRoomName.setText(roomName);

        // Set listeners to trigger Date -> Time selection
        btnCheckIn.setOnClickListener(v -> showDateTimeSelection(checkInCalendar, btnCheckIn));
        btnCheckOut.setOnClickListener(v -> showDateTimeSelection(checkOutCalendar, btnCheckOut));

        btnConfirm.setOnClickListener(v -> confirmBooking());
    }

    private void showDateTimeSelection(Calendar calendar, Button button) {
        // 1. Show Date Picker
        DatePickerDialog dateDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                    // 2. Once Date is picked, Show Time Picker
                    showTimePicker(calendar, button);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dateDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dateDialog.show();
    }

    private void showTimePicker(Calendar calendar, Button button) {
        TimePickerDialog timeDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    calendar.set(Calendar.MINUTE, minute);
                    calendar.set(Calendar.SECOND, 0);

                    // Format: dd/MM/yyyy HH:mm
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                    button.setText(sdf.format(calendar.getTime()));

                    calculateNightsAndTotal();
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true // true = 24 hour format
        );
        timeDialog.show();
    }

    private void calculateNightsAndTotal() {
        // Ensure user has selected both dates
        if (btnCheckIn.getText().toString().toLowerCase().contains("check") ||
                btnCheckOut.getText().toString().toLowerCase().contains("check")) {
            return;
        }

        // Logic Check: Check-out time must be after Check-in time
        if (checkOutCalendar.getTimeInMillis() <= checkInCalendar.getTimeInMillis()) {
            txtNights.setText("Check-out must be after Check-in");
            txtTotalPrice.setText("Total: ₹0");
            return;
        }

        // --- PRICING LOGIC ---
        // We calculate price based on "Nights" (Dates only), ignoring the specific time
        // to avoid issues where 11:00 PM to 9:00 AM next day counts as 0 days.

        Calendar dateOnlyIn = (Calendar) checkInCalendar.clone();
        resetTime(dateOnlyIn);

        Calendar dateOnlyOut = (Calendar) checkOutCalendar.clone();
        resetTime(dateOnlyOut);

        long diff = dateOnlyOut.getTimeInMillis() - dateOnlyIn.getTimeInMillis();
        int nights = (int) (diff / (1000 * 60 * 60 * 24));

        if (nights < 1) nights = 1; // Minimum 1 night charge

        int total = nights * pricePerNight;

        txtNights.setText("Duration: " + nights + " Night(s)");
        txtTotalPrice.setText("Total Price: ₹" + total);
    }

    // Helper to reset time to midnight for accurate day calculation
    private void resetTime(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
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

        String currentTotal = txtTotalPrice.getText().toString();
        if (currentTotal.isEmpty() || currentTotal.contains("₹0")) {
            Toast.makeText(this, "Please select valid dates and times", Toast.LENGTH_SHORT).show();
            return;
        }

        String totalPriceValue = currentTotal.replace("Total Price: ₹", "");

        Intent intent = new Intent(BookingActivity.this, PaymentActivity.class);
        intent.putExtra("roomName", roomName);
        intent.putExtra("roomId", roomId);
        intent.putExtra("guests", guests);
        intent.putExtra("guestName", guestName);
        intent.putExtra("totalPrice", totalPriceValue);
        // This will now pass the full string "dd/MM/yyyy HH:mm"
        intent.putExtra("checkIn", btnCheckIn.getText().toString());
        intent.putExtra("checkOut", btnCheckOut.getText().toString());

        startActivity(intent);
    }
}