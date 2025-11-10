// com.yourcompany.movietracker.model.Movie.java
package com.yourcompany.movietracker.model;

public class Movie {
    private int movieId;
    private String title;
    private String genre;
    private int releaseYear;
    private String duration; // Assuming duration is a String
    private String synopsis;
    private double averageRating; // To store the calculated average rating

    // Constructor
    public Movie(int movieId, String title, String genre, int releaseYear, String duration, String synopsis, double averageRating) {
        this.movieId = movieId;
        this.title = title;
        this.genre = genre;
        this.releaseYear = releaseYear;
        this.duration = duration;
        this.synopsis = synopsis;
        this.averageRating = averageRating;
    }

    // Getters
    public int getMovieId() { return movieId; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getReleaseYear() { return releaseYear; }
    public String getDuration() { return duration; }
    public String getSynopsis() { return synopsis; }
    public double getAverageRating() { return averageRating; }

    // Optional: Setters if you need to modify movie objects later
    // public void setTitle(String title) { this.title = title; }
    // ...

    @Override
    public String toString() {
        return "Movie{" +
                "movieId=" + movieId +
                ", title='" + title + '\'' +
                ", genre='" + genre + '\'' +
                ", releaseYear=" + releaseYear +
                ", averageRating=" + averageRating +
                '}';
    }
}