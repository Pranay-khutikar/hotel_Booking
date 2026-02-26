package com.example.hotelbookingapp;

import com.google.firebase.database.IgnoreExtraProperties;

@IgnoreExtraProperties
public class BookingModel {
    private String roomName, price, checkIn, checkOut, status, roomId;

    public BookingModel() {}

    public BookingModel(String roomName, String price, String checkIn, String checkOut, String status, String roomId) {
        this.roomName = roomName;
        this.price = price;
        this.checkIn = checkIn;   // Will now hold "dd/MM/yyyy HH:mm"
        this.checkOut = checkOut; // Will now hold "dd/MM/yyyy HH:mm"
        this.status = status;
        this.roomId = roomId;
    }

    public String getRoomName() { return roomName; }
    public String getPrice() { return price; }
    public String getCheckIn() { return checkIn; }
    public String getCheckOut() { return checkOut; }
    public String getStatus() { return status; }
    public String getRoomId() { return roomId; }

    public void setRoomName(String roomName) { this.roomName = roomName; }
    public void setPrice(String price) { this.price = price; }
    public void setCheckIn(String checkIn) { this.checkIn = checkIn; }
    public void setCheckOut(String checkOut) { this.checkOut = checkOut; }
    public void setStatus(String status) { this.status = status; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
}