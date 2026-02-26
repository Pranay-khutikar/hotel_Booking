package com.example.hotelbookingapp;

public class RoomModel {
    private String name;
    private String price;
    private String type;
    private String imagePath;
    private int image;

    public RoomModel() {}

    public RoomModel(String name, String price, String type, int image) {
        this.name = name;
        this.price = price;
        this.type = type;
        this.image = image;
    }

    public RoomModel(String name, String price, String type, String imagePath) {
        this.name = name;
        this.price = price;
        this.type = type;
        this.imagePath = imagePath;
    }

    public String getName() { return name; }
    public String getPrice() { return price; }
    public String getType() { return type; }
    public String getImagePath() { return imagePath; }
    public int getImage() { return image; }

    public void setName(String name) { this.name = name; }
    public void setPrice(String price) { this.price = price; }
    public void setType(String type) { this.type = type; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setImage(int image) { this.image = image; }
}