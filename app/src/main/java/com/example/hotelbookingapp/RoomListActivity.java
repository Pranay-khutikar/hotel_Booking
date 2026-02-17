package com.example.hotelbookingapp;

import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class RoomListActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    RoomAdapter adapter;
    List<RoomModel> roomList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_list);

        recyclerView = findViewById(R.id.recyclerRooms);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        roomList = new ArrayList<>();
        adapter = new RoomAdapter(this, roomList);
        recyclerView.setAdapter(adapter);

        String category = getIntent().getStringExtra("category");
        if (category == null) category = "Deluxe Room";

        // 🔥 FIREBASE: Fetch rooms matching the selected category
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Rooms");
        Query query = ref.orderByChild("type").equalTo(category);

        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                roomList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    RoomModel room = data.getValue(RoomModel.class);
                    roomList.add(room);
                }
                adapter.notifyDataSetChanged();
                if (roomList.isEmpty()) {
                    Toast.makeText(RoomListActivity.this, "No rooms available in this category.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(RoomListActivity.this, "Database Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}