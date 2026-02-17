package com.example.hotelbookingapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;

public class AdminAddRoomActivity extends AppCompatActivity {

    private EditText etName, etPrice;
    private Spinner spinnerCategory;
    private MaterialButton btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_room);

        // Initialize Views
        etName = findViewById(R.id.etAddRoomName);
        etPrice = findViewById(R.id.etAddRoomPrice);
        spinnerCategory = findViewById(R.id.spinnerRoomType);
        btnSave = findViewById(R.id.btnAddRoomSubmit);

        // Setup Spinner
        String[] categories = {"Deluxe Room", "Luxury Suite", "Family Room"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        // Button Listener
        btnSave.setOnClickListener(v -> saveRoomToFirebase());
    }

    private void saveRoomToFirebase() {
        String name = etName.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String type = spinnerCategory.getSelectedItem().toString();

        if (name.isEmpty() || price.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // 🔥 FIX: Mapping to your specific image names from the screenshot
        String drawableName;
        if (type.equals("Deluxe Room")) {
            drawableName = "deluxe1";
        } else if (type.equals("Luxury Suite")) {
            drawableName = "luxury1";
        } else {
            drawableName = "family1";
        }

        HashMap<String, Object> roomMap = new HashMap<>();
        roomMap.put("name", name);
        roomMap.put("price", "₹" + price);
        roomMap.put("type", type);
        roomMap.put("imagePath", drawableName); // Saving "deluxe1" etc. as String

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Rooms");

        // Disable button to prevent double clicks
        btnSave.setEnabled(false);
        btnSave.setText("SAVING...");

        ref.push().setValue(roomMap).addOnCompleteListener(task -> {
            btnSave.setEnabled(true);
            btnSave.setText("CONFIRM & SAVE");
            if (task.isSuccessful()) {
                Toast.makeText(this, "Room Listed Successfully! ✅", Toast.LENGTH_SHORT).show();
                finish();
            }
        }).addOnFailureListener(e -> {
            btnSave.setEnabled(true);
            btnSave.setText("CONFIRM & SAVE");
            // 🔥 This will tell you if the error is "Permission Denied"
            Toast.makeText(this, "Firebase Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        });
    }
}