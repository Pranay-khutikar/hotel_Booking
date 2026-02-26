package com.example.hotelbookingapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class RoomListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RoomAdapter adapter;
    private List<RoomModel> roomList;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_list);

        recyclerView = findViewById(R.id.recyclerRooms);
        progressBar = findViewById(R.id.progressBar);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        roomList = new ArrayList<>();
        adapter = new RoomAdapter(this, roomList);
        recyclerView.setAdapter(adapter);

        String category = getIntent().getStringExtra("category");
        final String queryCategory = (category != null) ? category : "Deluxe Room";

        fetchFirebaseData(queryCategory);
    }

    private void fetchFirebaseData(String category) {
        progressBar.setVisibility(View.VISIBLE);
        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("Rooms");

        // Querying rooms by type
        Query query = dbRef.orderByChild("type").equalTo(category);

        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                roomList.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    RoomModel room = postSnapshot.getValue(RoomModel.class);
                    roomList.add(room);
                }
                adapter.notifyDataSetChanged();
                progressBar.setVisibility(View.GONE);

                if (roomList.isEmpty()) {
                    Toast.makeText(RoomListActivity.this, "No " + category + "s found.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(RoomListActivity.this, "Database Error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}