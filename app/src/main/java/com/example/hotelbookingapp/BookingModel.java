package com.example.hotelbookingapp;

public class BookingModel {
    String roomName, price, checkIn, checkOut, status;

    public BookingModel(String roomName, String price, String checkIn, String checkOut, String status) {
        this.roomName = roomName;
        this.price = price;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.status = status;
    }

    public String getRoomName() { return roomName; }
    public String getPrice() { return price; }
    public String getCheckIn() { return checkIn; }
    public String getCheckOut() { return checkOut; }
    public String getStatus() { return status; }
}