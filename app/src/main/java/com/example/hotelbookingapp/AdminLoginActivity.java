package com.example.hotelbookingapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AdminLoginActivity extends AppCompatActivity {

    private EditText etUser, etPass;
    private Button btnLogin;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        etUser = findViewById(R.id.etAdminUser);
        etPass = findViewById(R.id.etAdminPass);
        btnLogin = findViewById(R.id.btnAdminLogin);
        progressBar = findViewById(R.id.adminLoginProgress);

        btnLogin.setOnClickListener(v -> handleLogin());
    }

    private void handleLogin() {
        String user = etUser.getText().toString().trim();
        String pass = etPass.getText().toString().trim();

        if (user.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Firebase keys cannot contain these characters
        if (user.contains(".") || user.contains("#") || user.contains("$") || user.contains("[") || user.contains("]")) {
            Toast.makeText(this, "Invalid characters in username", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnLogin.setVisibility(View.INVISIBLE);

        DatabaseReference adminRef = FirebaseDatabase.getInstance().getReference("Admins");

        adminRef.child(user).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                progressBar.setVisibility(View.GONE);
                btnLogin.setVisibility(View.VISIBLE);

                if (snapshot.exists()) {
                    // Assuming structure: Admins -> username -> password (String)
                    // If you stored it as an object, change this line.
                    String dbPass = snapshot.getValue(String.class);

                    if (dbPass != null && dbPass.equals(pass)) {
                        Toast.makeText(AdminLoginActivity.this, "Welcome Admin! 👑", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(AdminLoginActivity.this, AdminDashboardActivity.class));
                        finish();
                    } else {
                        Toast.makeText(AdminLoginActivity.this, "Incorrect Password", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(AdminLoginActivity.this, "Admin User Not Found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                btnLogin.setVisibility(View.VISIBLE);
                Toast.makeText(AdminLoginActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}