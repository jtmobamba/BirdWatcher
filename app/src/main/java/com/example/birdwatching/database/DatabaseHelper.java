package com.example.birdwatching.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.example.birdwatching.models.Bird;
import com.example.birdwatching.models.Trip;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "birdtrip.db";
    private static final int DB_VERSION = 1;

    // Trips table
    public static final String TABLE_TRIP = "trips";
    public static final String T_COL_ID = "id";
    public static final String T_COL_NAME = "name";
    public static final String T_COL_LOCATION = "location";
    public static final String T_COL_RECORDINGS = "recordings";
    public static final String T_COL_WEATHER = "weather";
    public static final String T_COL_DATE = "date";
    public static final String T_COL_TIME = "time";
    public static final String T_COL_HOURS = "hours";

    // Birds table
    public static final String TABLE_BIRD = "birds";
    public static final String B_COL_ID = "id";
    public static final String B_COL_TRIP_ID = "trip_id";
    public static final String B_COL_SPECIES = "species";
    public static final String B_COL_LOCATION = "location";
    public static final String B_COL_QUANTITY = "quantity";
    public static final String B_COL_BEHAVIOUR = "behaviour";
    public static final String B_COL_COMMENTS = "comments";
    public static final String B_COL_IMAGE = "image_blob";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTrips = "CREATE TABLE " + TABLE_TRIP + " (" +
                T_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                T_COL_NAME + " TEXT," +
                T_COL_LOCATION + " TEXT," +
                T_COL_RECORDINGS + " TEXT," +
                T_COL_WEATHER + " TEXT," +
                T_COL_DATE + " TEXT," +
                T_COL_TIME + " TEXT," +
                T_COL_HOURS + " TEXT" +
                ")";
        db.execSQL(createTrips);

        String createBirds = "CREATE TABLE " + TABLE_BIRD + " (" +
                B_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                B_COL_TRIP_ID + " INTEGER," +
                B_COL_SPECIES + " TEXT," +
                B_COL_LOCATION + " TEXT," +
                B_COL_QUANTITY + " INTEGER," +
                B_COL_BEHAVIOUR + " TEXT," +
                B_COL_COMMENTS + " TEXT," +
                B_COL_IMAGE + " BLOB," +
                "FOREIGN KEY(" + B_COL_TRIP_ID + ") REFERENCES " + TABLE_TRIP + "(" + T_COL_ID + ")" +
                ")";
        db.execSQL(createBirds);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BIRD);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRIP);
        onCreate(db);
    }

    // --- Trips CRUD ---
    public long insertTrip(ContentValues values){
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_TRIP, null, values);
    }

    public int updateTrip(long id, ContentValues values){
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE_TRIP, values, T_COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public int deleteTrip(long id){
        SQLiteDatabase db = getWritableDatabase();
        // delete birds for trip first
        db.delete(TABLE_BIRD, B_COL_TRIP_ID + "=?", new String[]{String.valueOf(id)});
        return db.delete(TABLE_TRIP, T_COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public List<Trip> getAllTrips(){
        List<Trip> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_TRIP, null, null, null, null, null, T_COL_ID + " DESC");
        while (c.moveToNext()){
            Trip t = new Trip();
            t.id = c.getLong(c.getColumnIndexOrThrow(T_COL_ID));
            t.name = c.getString(c.getColumnIndexOrThrow(T_COL_NAME));
            t.location = c.getString(c.getColumnIndexOrThrow(T_COL_LOCATION));
            t.recordings = c.getString(c.getColumnIndexOrThrow(T_COL_RECORDINGS));
            t.weather = c.getString(c.getColumnIndexOrThrow(T_COL_WEATHER));
            t.date = c.getString(c.getColumnIndexOrThrow(T_COL_DATE));
            t.time = c.getString(c.getColumnIndexOrThrow(T_COL_TIME));
            t.hours = c.getString(c.getColumnIndexOrThrow(T_COL_HOURS));
            list.add(t);
        }
        c.close();
        return list;
    }

    public Trip getTrip(long id){
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_TRIP, null, T_COL_ID+"=?", new String[]{String.valueOf(id)}, null, null, null);
        Trip t = null;
        if (c.moveToFirst()){
            t = new Trip();
            t.id = c.getLong(c.getColumnIndexOrThrow(T_COL_ID));
            t.name = c.getString(c.getColumnIndexOrThrow(T_COL_NAME));
            t.location = c.getString(c.getColumnIndexOrThrow(T_COL_LOCATION));
            t.recordings = c.getString(c.getColumnIndexOrThrow(T_COL_RECORDINGS));
            t.weather = c.getString(c.getColumnIndexOrThrow(T_COL_WEATHER));
            t.date = c.getString(c.getColumnIndexOrThrow(T_COL_DATE));
            t.time = c.getString(c.getColumnIndexOrThrow(T_COL_TIME));
            t.hours = c.getString(c.getColumnIndexOrThrow(T_COL_HOURS));
        }
        c.close();
        return t;
    }

    // --- Birds CRUD ---
    public long insertBird(ContentValues values){
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_BIRD, null, values);
    }

    public int updateBird(long id, ContentValues values){
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE_BIRD, values, B_COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public int deleteBird(long id){
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_BIRD, B_COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public List<Bird> getBirdsForTrip(long tripId){
        List<Bird> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_BIRD, null, B_COL_TRIP_ID+"=?", new String[]{String.valueOf(tripId)}, null, null, B_COL_ID+" DESC");
        while (c.moveToNext()){
            Bird b = new Bird();
            b.id = c.getLong(c.getColumnIndexOrThrow(B_COL_ID));
            b.tripId = c.getLong(c.getColumnIndexOrThrow(B_COL_TRIP_ID));
            b.species = c.getString(c.getColumnIndexOrThrow(B_COL_SPECIES));
            b.location = c.getString(c.getColumnIndexOrThrow(B_COL_LOCATION));
            b.quantity = c.getInt(c.getColumnIndexOrThrow(B_COL_QUANTITY));
            b.behaviour = c.getString(c.getColumnIndexOrThrow(B_COL_BEHAVIOUR));
            b.comments = c.getString(c.getColumnIndexOrThrow(B_COL_COMMENTS));
            byte[] blob = c.getBlob(c.getColumnIndexOrThrow(B_COL_IMAGE));
            if (blob != null) {
                b.image = BitmapFactory.decodeByteArray(blob, 0, blob.length);
            }
            list.add(b);
        }
        c.close();
        return list;
    }
}