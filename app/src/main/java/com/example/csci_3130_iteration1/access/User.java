package com.example.csci_3130_iteration1.access;

public abstract class User {
    String userType;

    public User(String userType){
        this.userType = userType;
    }

    public String getUserType(){
        return userType;
    }
}
