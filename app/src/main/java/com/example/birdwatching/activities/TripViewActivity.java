package com.example.birdwatching.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.birdwatching.R;
import com.example.birdwatching.adapters.TripAdapter;
import com.example.birdwatching.database.DatabaseHelper;
import com.example.birdwatching.models.Trip;

import java.util.List;

public class TripViewActivity extends AppCompatActivity implements TripAdapter.TripListener {

    RecyclerView rv;
    DatabaseHelper db;
    TripAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_view);
        rv = findViewById(R.id.rvTrips);
        db = new DatabaseHelper(this);
        rv.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTrips();
    }

    private void loadTrips(){
        List<Trip> trips = db.getAllTrips();
        adapter = new TripAdapter(trips, this);
        rv.setAdapter(adapter);
    }

    public void onEdit(Trip trip) {
        Intent i = new Intent(this, AddTripActivity.class);
        i.putExtra("tripId", trip.id);
        startActivity(i);
    }

    public void onDelete(Trip trip) {
        new AlertDialog.Builder(this)
                .setTitle("Delete trip?")
                .setMessage("Delete this trip and its birds?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.deleteTrip(trip.id);
                    Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                    loadTrips();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public void onOpenBirds(Trip trip) {
        Intent i = new Intent(this, BirdViewActivity.class);
        i.putExtra("tripId", trip.id);
        i.putExtra("tripName", trip.name);
        startActivity(i);
    }
}