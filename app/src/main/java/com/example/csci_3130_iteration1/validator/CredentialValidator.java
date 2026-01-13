package com.example.csci_3130_iteration1.validator;

import androidx.core.util.PatternsCompat;

public class CredentialValidator {
    public boolean isEmptyEmailAddress(String s) {
        return s.isEmpty();
    }

    public boolean isValidEmailAddress(String mail) {
        return mail != null && PatternsCompat.EMAIL_ADDRESS.matcher(mail).matches();
    }

    public boolean isDALEmailAddress(String mail) {
        return isValidEmailAddress(mail) && mail.toLowerCase().endsWith("@dal.ca");
    }

    public boolean isValidPassword(String password) {
        if (password == null) return false;
        //at least one lower, upper, digit and at least 8 characters long
        return password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$");
    }

    public boolean isValidRole(String role) {
        return !role.equals("Select your role");
    }

    public boolean isEmptyUserName(String s) {
        return s.isEmpty();
    }

    public boolean isEmptyPhoneNumber(String s) {
        return s.isEmpty();
    }

    public boolean isValidUserName(String username) {
        if(username == null) return false;

        return true;
    }

    public boolean isValidPhoneNumber(String number) {
        if(number == null) return false;

        return number.matches("\\d{10}");
    }
}
