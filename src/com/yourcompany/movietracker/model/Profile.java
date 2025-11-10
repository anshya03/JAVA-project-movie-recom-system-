package com.yourcompany.movietracker.model;

public class Profile {
    private int profileId;
    private int userId;
    private String bio;
    private String location;

    // Constructor
    public Profile(int profileId, int userId, String bio, String location) {
        this.profileId = profileId;
        this.userId = userId;
        this.bio = bio;
        this.location = location;
    }

    // Getters
    public int getProfileId() { return profileId; }
    public int getUserId() { return userId; }
    public String getBio() { return bio; }
    public String getLocation() { return location; }

    // Setters (needed if you allow editing)
    public void setBio(String bio) { this.bio = bio; }
    public void setLocation(String location) { this.location = location; }
}