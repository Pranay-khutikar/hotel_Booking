package com.example.hotelbookingapp;

public class ReviewModel {
    private String userName;
    private String rating;
    private String comment;

    public ReviewModel(String userName, String rating, String comment) {
        this.userName = userName;
        this.rating = rating;
        this.comment = comment;
    }

    public String getUserName() { return userName; }
    public String getRating() { return rating; }
    public String getComment() { return comment; }
}