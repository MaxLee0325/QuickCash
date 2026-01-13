package com.example.csci_3130_iteration1.models;

public class UserProfile {
    private String userEmail, userRole, profileId;
    private int totalRatings, numberOfRatings;
    private double averageRating;

    public UserProfile() {}

    public UserProfile(String userEmail, String userRole, int totalRatings, int numberOfRatings, String id) {
        this.userEmail = userEmail;
        this.userRole = userRole;
        this.totalRatings = totalRatings;
        this.numberOfRatings = numberOfRatings;
        this.profileId = id;
        updateAverageRating();
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getUserRole() {
        return userRole;
    }

    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }

    public int getTotalRatings() {
        return totalRatings;
    }

    public void setTotalRatings(int totalRatings) {
        this.totalRatings = totalRatings;
    }

    public int getNumberOfRatings() {
        return numberOfRatings;
    }

    public void setNumberOfRatings(int numberOfRatings) {
        this.numberOfRatings = numberOfRatings;
    }

    public void updateAverageRating() {
        if (numberOfRatings > 0) {
            averageRating = (double) totalRatings / numberOfRatings;
        } else {
            averageRating = 0.0;
        }
    }

    public void addRating(int rating) {
        totalRatings += rating;
        numberOfRatings++;
        updateAverageRating();
    }

    public double getAverageRating() {return averageRating;}
    public String getProfileId() {
        return profileId;
    }
    public void setProfileId(String profileId) {
        this.profileId = profileId;
    }
}
