package com.yourcompany.movietracker.model;

import java.sql.Timestamp; // For the created_at timestamp

public class Review {
    private int reviewId;
    private int userId;
    private int movieId;
    private double rating;
    private String reviewText;
    private Timestamp createdAt;
    private String username; // To store the reviewer's username for display

    // Constructor
    public Review(int reviewId, int userId, int movieId, double rating, String reviewText, Timestamp createdAt, String username) {
        this.reviewId = reviewId;
        this.userId = userId;
        this.movieId = movieId;
        this.rating = rating;
        this.reviewText = reviewText;
        this.createdAt = createdAt;
        this.username = username;
    }

    // Getters
    public int getReviewId() { return reviewId; }
    public int getUserId() { return userId; }
    public int getMovieId() { return movieId; }
    public double getRating() { return rating; }
    public String getReviewText() { return reviewText; }
    public Timestamp getCreatedAt() { return createdAt; }
    public String getUsername() { return username; }

    // You might need setters if you allow editing of reviews in the UI
    // public void setRating(double rating) { this.rating = rating; }
    // public void setReviewText(String reviewText) { this.reviewText = reviewText; }
}