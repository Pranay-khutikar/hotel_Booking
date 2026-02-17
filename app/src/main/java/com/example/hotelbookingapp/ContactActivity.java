package com.example.hotelbookingapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView; // Or com.google.android.material.card.MaterialCardView

public class ContactActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact);

        // We use FindViewById by index of the cards in the Layout
        // (Since we didn't give them specific IDs in the XML, we can set OnClickListener on the parents)
        // ideally, you should add IDs to the Cards in XML: id/cardPhone, id/cardEmail, id/cardMap

        // For now, let's assume you add IDs to the XML like this:
        // Card 1: android:id="@+id/cardPhone"
        // Card 2: android:id="@+id/cardEmail"
        // Card 3: android:id="@+id/cardMap"

        // OR simply display the page statically (it looks good).
        // Here is the code IF you added IDs:

        /*
        findViewById(R.id.cardPhone).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:+919876543210"));
            startActivity(intent);
        });

        findViewById(R.id.cardEmail).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:support@grandsapphire.com"));
            startActivity(intent);
        });

        findViewById(R.id.cardMap).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("geo:0,0?q=Nariman+Point,+Mumbai"));
            startActivity(intent);
        });
        */
    }
}