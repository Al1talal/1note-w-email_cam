package com.example.mynotesapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int LOCATION_CODE = 100;

    // UI Elements
    private EditText titleInput, contentInput;
    private TextView locationText;
    private Button saveButton, deleteButton;
    private ListView notesListView;

    // GPS
    private FusedLocationProviderClient gpsClient;
    private double latitude = 0;
    private double longitude = 0;

    // Firebase
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String currentUserId = "user123"; // This is a placeholder for a real user ID

    // Data storage
    private ArrayList<Note> notesList;
    private ArrayList<String> notesDisplay;
    private ArrayAdapter<String> adapter;
    private int selectedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Log.d(TAG, "onCreate called");

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Connect to UI elements
        titleInput = findViewById(R.id.titleInput);
        contentInput = findViewById(R.id.contentInput);
        locationText = findViewById(R.id.locationText);
        saveButton = findViewById(R.id.saveButton);
        deleteButton = findViewById(R.id.deleteButton);
        notesListView = findViewById(R.id.notesListView);

        // Setup data lists
        notesList = new ArrayList<>();
        notesDisplay = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, notesDisplay);
        notesListView.setAdapter(adapter);

        // Load notes from Firebase
        loadNotesFromFirestore();

        // Setup GPS
        gpsClient = LocationServices.getFusedLocationProviderClient(this);
        getGPSLocation();

        // When user clicks a note in the list
        notesListView.setOnItemClickListener((parent, view, position, id) -> {
            selectedPosition = position;
            Note note = notesList.get(position);
            titleInput.setText(note.getTitle());
            contentInput.setText(note.getContent());
            Toast.makeText(this, "Note selected", Toast.LENGTH_SHORT).show();
        });

        // What happens when Save button clicked
        saveButton.setOnClickListener(v -> {
            String title = titleInput.getText().toString();
            String content = contentInput.getText().toString();

            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(this, "Fill all fields!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create a new note object
            Note note = new Note(title, content, latitude, longitude, currentUserId);

            // Save the note to a "notes" collection in Firestore
            db.collection("notes")
                    .add(note)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Note saved!", Toast.LENGTH_SHORT).show();
                        Log.d(TAG, "Note saved to Firebase with ID: " + documentReference.getId());

                        // Add these lines to immediately update the list
                        note.setDocumentId(documentReference.getId());
                        notesList.add(note);
                        String displayContent = note.getContent();
                        if (displayContent == null) displayContent = "";
                        String display = note.getTitle() + " - " + displayContent.substring(0, Math.min(20, displayContent.length())) + "...";
                        notesDisplay.add(display);
                        adapter.notifyDataSetChanged();

                        // Clear inputs after successful save
                        titleInput.setText("");
                        contentInput.setText("");
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error saving note!", Toast.LENGTH_SHORT).show();
                        Log.w(TAG, "Error adding document", e);
                    });
        });

        // What happens when Delete button clicked
        deleteButton.setOnClickListener(v -> {
            if (selectedPosition >= 0 && selectedPosition < notesList.size()) {
                // Get the ID of the note to delete
                String noteIdToDelete = notesList.get(selectedPosition).getDocumentId();

                if (noteIdToDelete == null || noteIdToDelete.isEmpty()) {
                    Toast.makeText(this, "Cannot delete note, ID is missing.", Toast.LENGTH_SHORT).show();
                    return;
                }

                db.collection("notes").document(noteIdToDelete)
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Note deleted!", Toast.LENGTH_SHORT).show();
                            Log.d(TAG, "Note deleted from Firebase: " + noteIdToDelete);
                            // The list will update automatically because of the snapshot listener

                            // Clear selection and input fields
                            titleInput.setText("");
                            contentInput.setText("");
                            selectedPosition = -1;
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Error deleting note!", Toast.LENGTH_SHORT).show();
                            Log.w(TAG, "Error deleting document", e);
                        });
            } else {
                Toast.makeText(this, "Select a note first!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadNotesFromFirestore() {
        db.collection("notes")
                // .whereEqualTo("userId", currentUserId) // Use this later to show only the current user's notes
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.w(TAG, "Listen failed.", error);
                        return;
                    }

                    notesList.clear();
                    notesDisplay.clear();

                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            Note note = doc.toObject(Note.class);
                            note.setDocumentId(doc.getId()); // Store the unique document ID
                            notesList.add(note);

                            String displayContent = note.getContent();
                            if (displayContent == null) displayContent = "";
                            String display = note.getTitle() + " - " + displayContent.substring(0, Math.min(20, displayContent.length())) + "...";
                            notesDisplay.add(display);
                        }
                    }

                    adapter.notifyDataSetChanged(); // Update the list on the screen
                    Log.d(TAG, "Notes list updated from Firebase.");
                });
    }

    private void getGPSLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_CODE);
            return;
        }

        gpsClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                latitude = location.getLatitude();
                longitude = location.getLongitude();
                locationText.setText("Location: " + latitude + ", " + longitude);
                Log.d(TAG, "GPS captured: " + latitude + ", " + longitude);
            } else {
                locationText.setText("Location: Unable to get GPS");
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission was granted, try to get the location again
                getGPSLocation();
            } else {
                // Permission was denied
                Toast.makeText(this, "Location permission is required to save note location.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause called");
    }
}