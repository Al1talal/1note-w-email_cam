package com.example.mynotesapp;

public class Category {
    private String id;
    private String name;
    private String color;
    private String userId;

    public Category() { }

    public Category(String name, String color, String userId) {
        this.name = name;
        this.color = color;
        this.userId = userId;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getColor() { return color; }
    public String getUserId() { return userId; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setColor(String color) { this.color = color; }
    public void setUserId(String userId) { this.userId = userId; }
}
