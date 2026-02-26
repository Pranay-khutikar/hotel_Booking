package com.example.hotelbookingapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class AddReviewActivity extends AppCompatActivity {

    private RatingBar ratingBar;
    private TextInputEditText etComment;
    private MaterialButton btnSubmit;
    private String roomId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_review);

        // 1. Get Room ID passed from BookingAdapter
        roomId = getIntent().getStringExtra("roomId");

        // 2. Initialize Views
        ratingBar = findViewById(R.id.ratingBar);
        etComment = findViewById(R.id.etReviewComment);
        btnSubmit = findViewById(R.id.btnSubmitReview);

        // 3. Handle Submit Button
        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitReview();
            }
        });
    }

    private void submitReview() {
        float rating = ratingBar.getRating();
        String comment = etComment.getText().toString().trim();

        if (rating == 0) {
            Toast.makeText(this, "Please select a star rating", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(comment)) {
            Toast.makeText(this, "Please write a brief comment about your stay", Toast.LENGTH_SHORT).show();
            return;
        }

        // 4. Save to Firebase
        // Path: Reviews -> {roomId} -> {uniqueID}
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Reviews").child(roomId);
        String reviewId = ref.push().getKey();

        // Get current user name (fallback to "Guest" if not logged in)
        String userName = "Guest User";
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            userName = FirebaseAuth.getInstance().getCurrentUser().getDisplayName();
            if (TextUtils.isEmpty(userName)) {
                userName = FirebaseAuth.getInstance().getCurrentUser().getEmail();
            }
        }

        HashMap<String, Object> reviewMap = new HashMap<>();
        reviewMap.put("name", userName);
        reviewMap.put("rating", String.valueOf(rating));
        reviewMap.put("comment", comment);

        if (reviewId != null) {
            btnSubmit.setEnabled(false); // Prevent double clicking
            ref.child(reviewId).setValue(reviewMap).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(AddReviewActivity.this, "Review posted! Thank you.", Toast.LENGTH_SHORT).show();
                    finish(); // Go back to the previous screen
                } else {
                    btnSubmit.setEnabled(true);
                    Toast.makeText(AddReviewActivity.this, "Failed to post review. Try again.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}