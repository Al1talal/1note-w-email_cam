package com.example.mynotesapp;

import com.google.firebase.firestore.Exclude;

public class Note {private String title;
    private String content;
    private double latitude;
    private double longitude;
    private String userId;

    // This field will hold the unique ID from Firestore
    private String documentId;

    // IMPORTANT: A no-argument constructor is required for Firestore deserialization
    public Note() {}

    public Note(String title, String content, double latitude, double longitude, String userId) {
        this.title = title;
        this.content = content;
        this.latitude = latitude;
        this.longitude = longitude;
        this.userId = userId;
    }

    // --- Getters ---
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getUserId() { return userId; }

    // --- Getter and Setter for the Document ID ---
    @Exclude // This tells Firestore not to save this field back to the database
    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }
}

