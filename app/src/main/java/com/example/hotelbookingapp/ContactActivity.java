package com.example.hotelbookingapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class ContactActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact);

        // Make sure you have added these IDs to your CardViews in activity_contact.xml
        // android:id="@+id/cardPhone"
        // android:id="@+id/cardEmail"
        // android:id="@+id/cardMap"

        // Phone Intent
        findViewById(R.id.cardPhone).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:+919876543210"));
            startActivity(intent);
        });

        // Email Intent
        findViewById(R.id.cardEmail).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:support@hotelapp.com"));
            startActivity(intent);
        });

        // Map Intent
        findViewById(R.id.cardMap).setOnClickListener(v -> {
            // Opens location in Google Maps
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=Gateway+of+India,+Mumbai");
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");

            // Check if Maps is installed, otherwise just open browser
            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                startActivity(new Intent(Intent.ACTION_VIEW, gmmIntentUri));
            }
        });
    }
}