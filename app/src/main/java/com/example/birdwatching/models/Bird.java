package com.example.birdwatching.models;

import android.graphics.Bitmap;

public class Bird {
    public long id;
    public long tripId;
    public String species;
    public String location;
    public int quantity;
    public String behaviour;
    public String comments;
    public Bitmap image; // stored as BLOB in DB; show as Bitmap in app
}