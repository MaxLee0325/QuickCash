package com.example.csci_3130_iteration1.validator;

import androidx.core.util.PatternsCompat;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JobPostValidator extends Validator {

    public boolean isValidSalary(String s) {
        String regex = "^\\d+(\\.\\d+)?$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(s);
        return matcher.matches();
    }

    public String validateJobPost(String jobTitle, String jobDescription, String jobType, String jobSalary,String jobLocation){
        if (isEmptyInput(jobTitle)) {
            return "The job title can not be empty.";
        }
        if (isEmptyInput(jobDescription)) {
            return "The job description can not be empty.";
        }
        if (!isValidInput(jobType, "Select a job type")){
            return "Choose a valid job type.";
        }
        if (!isValidSalary(jobSalary)){
            return "Please input a valid salary.";
        }
        if (isEmptyInput(jobLocation)) {
            return "The location can not be empty.";
        }
        if (!isValidSalary(jobSalary)){
            return "Please input a valid salary.";
        }
        return "";
    }
}
