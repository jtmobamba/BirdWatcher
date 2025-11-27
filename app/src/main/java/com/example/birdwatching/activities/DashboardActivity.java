package com.example.birdwatching.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.example.birdwatching.R;


public class DashboardActivity extends AppCompatActivity {

    CardView cardAddTrip, cardTripView, cardAddBird, cardBirdView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        cardAddTrip = findViewById(R.id.cardAddTrip);
        cardTripView = findViewById(R.id.cardTripView);
        cardAddBird = findViewById(R.id.cardAddBird);
        cardBirdView = findViewById(R.id.cardBirdView);

        // Navigate to Add Trip Screen
        cardAddTrip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardActivity.this, AddTripActivity.class));
            }
        });

        // Navigate to Trip View Screen
        cardTripView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardActivity.this, TripViewActivity.class));
            }
        });

        // Navigate to Add Bird Screen
        cardAddBird.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardActivity.this, AddBirdActivity.class));
            }
        });

        // Navigate to Bird View Screen
        cardBirdView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardActivity.this, BirdViewActivity.class));
            }
        });
    }
}
