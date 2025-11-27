package com.example.birdwatching.activities;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.birdwatching.R;
import com.example.birdwatching.database.DatabaseHelper;
import com.example.birdwatching.models.Bird;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class AddBirdActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_PICK = 101;
    Spinner spinnerSpecies;
    EditText etLocation, etQuantity, etBehaviour, etComments;
    Button btnPickImage, btnSave;
    ImageView ivPreview;
    byte[] imageBytes = null;
    DatabaseHelper db;
    long tripId = -1;
    Long editingBirdId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_bird);

        spinnerSpecies = findViewById(R.id.spinnerSpecies);
        etLocation = findViewById(R.id.etBirdLocation);
        etQuantity = findViewById(R.id.etBirdQuantity);
        etBehaviour = findViewById(R.id.etBirdBehaviour);
        etComments = findViewById(R.id.etBirdComments);
        btnPickImage = findViewById(R.id.btnPickImage);
        btnSave = findViewById(R.id.btnSaveBird);
        ivPreview = findViewById(R.id.ivBirdPreview);
        db = new DatabaseHelper(this);

        String[] species = {"Pigeon","Duck","Parrot","Hummingbird","Owl"};
        spinnerSpecies.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, species));

        if (getIntent() != null){
            tripId = getIntent().getLongExtra("tripId", -1);
            if (getIntent().hasExtra("birdId")) {
                editingBirdId = getIntent().getLongExtra("birdId", -1);
                loadBirdForEdit(editingBirdId);
            }
        }

        btnPickImage.setOnClickListener(v -> pickImage());

        btnSave.setOnClickListener(v -> saveBird());
    }

    private void loadBirdForEdit(long id){
        // load bird detail from DB
        // For simplicity: find bird in list for the trip - using DB query
        // The DatabaseHelper does not have getBirdById; we'll do a quick read
        // (for brevity we reuse getBirdsForTrip and match id)
        if (tripId >= 0) {
            for (Bird b : db.getBirdsForTrip(tripId)) {
                if (b.id == id){
                    spinnerSpecies.setSelection(((ArrayAdapter)spinnerSpecies.getAdapter()).getPosition(b.species));
                    etLocation.setText(b.location);
                    etQuantity.setText(String.valueOf(b.quantity));
                    etBehaviour.setText(b.behaviour);
                    etComments.setText(b.comments);
                    if (b.image != null){
                        ivPreview.setImageBitmap(b.image);
                        // convert bitmap to bytes
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        b.image.compress(Bitmap.CompressFormat.PNG, 100, baos);
                        imageBytes = baos.toByteArray();
                    }
                    break;
                }
            }
        }
    }

    private void pickImage(){
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_IMAGE_PICK);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data){
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_PICK && resultCode == RESULT_OK){
            if (data != null){
                Uri uri = data.getData();
                try {
                    imageBytes = readBytesFromUri(uri);
                    Bitmap bm = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                    ivPreview.setImageBitmap(bm);
                } catch (Exception e){
                    e.printStackTrace();
                    Toast.makeText(this, "Image load failed", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private byte[] readBytesFromUri(Uri uri) throws Exception {
        ContentResolver cr = getContentResolver();
        InputStream is = cr.openInputStream(uri);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = is.read(buf)) > 0) {
            baos.write(buf, 0, n);
        }
        is.close();
        return baos.toByteArray();
    }

    private void saveBird(){
        String species = (String) spinnerSpecies.getSelectedItem();
        if (TextUtils.isEmpty(species)){
            Toast.makeText(this, "Select species", Toast.LENGTH_SHORT).show();
            return;
        }
        int qty = 1;
        try {
            qty = Integer.parseInt(etQuantity.getText().toString().trim());
        } catch (Exception e) { qty = 1; }

        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.B_COL_TRIP_ID, tripId);
        cv.put(DatabaseHelper.B_COL_SPECIES, species);
        cv.put(DatabaseHelper.B_COL_LOCATION, etLocation.getText().toString().trim());
        cv.put(DatabaseHelper.B_COL_QUANTITY, qty);
        cv.put(DatabaseHelper.B_COL_BEHAVIOUR, etBehaviour.getText().toString().trim());
        cv.put(DatabaseHelper.B_COL_COMMENTS, etComments.getText().toString().trim());
        if (imageBytes != null) cv.put(DatabaseHelper.B_COL_IMAGE, imageBytes);

        if (editingBirdId != null && editingBirdId > 0) {
            int rows = db.updateBird(editingBirdId, cv);
            if (rows > 0) Toast.makeText(this, "Bird updated", Toast.LENGTH_SHORT).show();
        } else {
            long id = db.insertBird(cv);
            if (id > 0) Toast.makeText(this, "Bird added", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}