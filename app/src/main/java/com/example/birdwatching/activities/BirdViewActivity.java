package com.example.birdwatching.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.birdwatching.R;
import com.example.birdwatching.adapters.BirdAdapter;
import com.example.birdwatching.database.DatabaseHelper;
import com.example.birdwatching.models.Bird;

import java.util.List;

public class BirdViewActivity extends AppCompatActivity implements BirdAdapter.BirdListener {

    RecyclerView rv;
    DatabaseHelper db;
    long tripId;
    BirdAdapter adapter;
    TextView tvHeader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bird_view);
        rv = findViewById(R.id.rvBirds);
        tvHeader = findViewById(R.id.tvBirdHeader);
        rv.setLayoutManager(new LinearLayoutManager(this));
        db = new DatabaseHelper(this);

        tripId = getIntent().getLongExtra("tripId", -1);
        String tripName = getIntent().getStringExtra("tripName");
        tvHeader.setText("Trip: " + (tripName != null ? tripName : ""));

        findViewById(R.id.btnAddBird).setOnClickListener(v -> {
            Intent i = new Intent(this, AddBirdActivity.class);
            i.putExtra("tripId", tripId);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBirds();
    }

    private void loadBirds() {
        List<Bird> birds = db.getBirdsForTrip(tripId);
        adapter = new BirdAdapter(birds, this);
        rv.setAdapter(adapter);
    }

    @Override
    public void onEdit(Bird bird) {
        Intent i = new Intent(this, AddBirdActivity.class);
        i.putExtra("birdId", bird.id);
        i.putExtra("tripId", bird.tripId);
        startActivity(i);
    }

    @Override
    public void onDelete(Bird bird) {
        int rows = db.deleteBird(bird.id);
        if (rows > 0) Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
        loadBirds();
    }
}