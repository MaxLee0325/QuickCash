package com.example.csci_3130_iteration1.validator;

public abstract class Validator {
    public boolean isEmptyInput(String s) {
        return s.isEmpty();
    }

    public boolean isValidInput(String input, String nonValidString){
        return !input.equals(nonValidString);
    }
}