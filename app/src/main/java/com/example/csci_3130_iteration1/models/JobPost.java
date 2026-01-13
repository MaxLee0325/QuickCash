package com.example.csci_3130_iteration1.models;
import java.io.Serializable;

public class JobPost implements Serializable {
    private String jobTitle;
    private String jobDescription;
    private String jobType;
    private String jobLocation;
    private String relevantInfo;
    private String authorName;
    private String authorEmail;
    private String jobId;
    private String salary;
    private String instructions;
    private String timeStamp;

    // Explicit no-argument constructor (required by Firebase)
    public JobPost(String softwareEngineer, String halifax, String s, String number, String applyOnlinePlease) {
    }
    public JobPost(){}
    public JobPost(String jobTitle, String jobDescription, String jobType, String salary, String jobLocation, String relevantInfo, String authorName, String authorEmail, String id, String instructions) {
        this.jobTitle = jobTitle;
        this.jobDescription = jobDescription;
        this.jobType = jobType;
        this.jobLocation = jobLocation;
        this.authorName = authorName;
        this.authorEmail = authorEmail;
        this.relevantInfo = relevantInfo;
        this.jobId = id;
        this.salary = salary;
        this.instructions = instructions;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public String getJobType() {
        return jobType;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public String getJobLocation() {
        return jobLocation;
    }

    public void setJobLocation(String jobLocation) {
        this.jobLocation = jobLocation;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getAuthorEmail() {
        return authorEmail;
    }

    public void setAuthorEmail(String authorEmail) {
        this.authorEmail = authorEmail;
    }

    public String getRelevantInfo() {
        return relevantInfo;
    }

    public void setRelevantInfo(String relevantInfo) {
        this.relevantInfo = relevantInfo;
    }

    public String getJobId() { return jobId;}

    public String getSalary() { return salary; }

    public void setSalary(String salary) { this.salary = salary; }

    public String getInstructions() { return instructions; }

    public void setInstructions(String instructions) { this.instructions = instructions; }
    public String getTimeStamp() {
        return timeStamp;
    }
    public void setTimeStamp(String timeStamp) {
        this.timeStamp = timeStamp;
    }
}
