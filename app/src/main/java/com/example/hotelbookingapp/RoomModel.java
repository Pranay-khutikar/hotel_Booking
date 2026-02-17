package com.example.hotelbookingapp;

public class RoomModel {
    private String name;
    private String price;
    private String type;
    private String imagePath; // Stores the Firebase Storage URL or local URI
    private int image;        // For local resource fallback (e.g., R.drawable.deluxe1)

    // 🔥 REQUIRED: Empty constructor for Firebase data mapping
    public RoomModel() {}

    // Constructor for local/static data
    public RoomModel(String name, String price, String type, int image) {
        this.name = name;
        this.price = price;
        this.type = type;
        this.image = image;
    }

    // Constructor for dynamic cloud data
    public RoomModel(String name, String price, String type, String imagePath) {
        this.name = name;
        this.price = price;
        this.type = type;
        this.imagePath = imagePath;
    }

    // Getters
    public String getName() { return name; }
    public String getPrice() { return price; }
    public String getType() { return type; }
    public String getImagePath() { return imagePath; }
    public int getImage() { return image; }

    // 🔥 Setters: These are essential for Firebase to write data into the object
    public void setName(String name) { this.name = name; }
    public void setPrice(String price) { this.price = price; }
    public void setType(String type) { this.type = type; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setImage(int image) { this.image = image; }
}