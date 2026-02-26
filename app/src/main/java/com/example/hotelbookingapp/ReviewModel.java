package com.example.hotelbookingapp;

import com.google.firebase.database.IgnoreExtraProperties;
import com.google.firebase.database.PropertyName;

@IgnoreExtraProperties
public class ReviewModel {
    private String userName;
    private String rating;
    private String comment;

    // Required empty constructor for Firebase
    public ReviewModel() {}

    public ReviewModel(String userName, String rating, String comment) {
        this.userName = userName;
        this.rating = rating;
        this.comment = comment;
    }

    // This annotation tells Firebase to look for the "name" key in JSON
    @PropertyName("name")
    public String getUserName() { return userName; }

    @PropertyName("name")
    public void setUserName(String userName) { this.userName = userName; }

    public String getRating() { return rating; }
    public void setRating(String rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}