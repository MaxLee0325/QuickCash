package com.example.csci_3130_iteration1.models;

import java.io.Serializable;

public class JobApplication implements Serializable {
    private String jobId;
    private String applicantFirstName;
    private String applicantLastName;
    private String employerEmail;
    private String applicantPhone;
    private String applicantAddress;
    private String applicantZipCode;
    private boolean eligibleToWork;
    private float yearsOfExperience;
    private String linkedInUrl;
    private String additionalDetails;
    private String userEmail;
    private String coverLetter;
    private String status;
    private String applicationId;
    private String jobTitle;
    private String jobType;
    private String inputEmail;
    private String employerToken;
    private String employeeToken;

    private String employerName;

    public JobApplication() {}

    public JobApplication(String jobId, String applicantFirstName, String inputEmail, String coverLetter, String status, String applicationId, String jobTitle, String jobType, String employerEmail, String applicantPhone, String applicantAddress, String applicantZipCode, boolean eligibleToWork, float yearsOfExperience, String linkedInUrl, String additionalDetails, String applicantLastName, String userEmail, String employeeToken, String employerToken, String employerName) {
        this.jobId = jobId;
        this.applicantFirstName = applicantFirstName;
        this.inputEmail = inputEmail;
        this.coverLetter = coverLetter;
        this.status = status;
        this.applicationId = applicationId;
        this.jobTitle = jobTitle;
        this.jobType = jobType;
        this.employerEmail = employerEmail;
        this.applicantPhone = applicantPhone;
        this.applicantAddress = applicantAddress;
        this.applicantZipCode = applicantZipCode;
        this.eligibleToWork = eligibleToWork;
        this.yearsOfExperience = yearsOfExperience;
        this.linkedInUrl = linkedInUrl;
        this.additionalDetails = additionalDetails;
        this.applicantLastName = applicantLastName;
        this.userEmail = userEmail;
        this.employeeToken = employeeToken;
        this.employerToken = employerToken;
        this.employerName = employerName;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getApplicantFirstName() {
        return applicantFirstName;
    }

    public void setApplicantFirstName(String applicantFirstName) {
        this.applicantFirstName = applicantFirstName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getCoverLetter() {
        return coverLetter;
    }

    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getJobType() {
        return jobType;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public String getEmployerEmail() {
        return employerEmail;
    }

    public void setEmployerEmail(String employerEmail) {
        this.employerEmail = employerEmail;
    }

    public String getApplicantPhone() {
        return applicantPhone;
    }

    public void setApplicantPhone(String applicantPhone) {
        this.applicantPhone = applicantPhone;
    }

    public String getApplicantAddress() {
        return applicantAddress;
    }

    public void setApplicantAddress(String applicantAddress) {
        this.applicantAddress = applicantAddress;
    }

    public String getApplicantZipCode() {
        return applicantZipCode;
    }

    public void setApplicantZipCode(String applicantZipCode) {
        this.applicantZipCode = applicantZipCode;
    }

    public boolean isEligibleToWork() {
        return eligibleToWork;
    }

    public void setEligibleToWork(boolean eligibleToWork) {
        this.eligibleToWork = eligibleToWork;
    }

    public float getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(float yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public String getAdditionalDetails() {
        return additionalDetails;
    }

    public void setAdditionalDetails(String additionalDetails) {
        this.additionalDetails = additionalDetails;
    }
    public String getApplicantLastName() {
        return applicantLastName;
    }

    public void setApplicantLastName(String applicantLastName) {
        this.applicantLastName = applicantLastName;
    }

    public String getInputEmail() {
       return inputEmail;
    }

    public void setInputEmail(String inputEmail) {
        this.inputEmail = inputEmail;
    }

    public String getEmployerToken() {
        return employerToken;
    }

    public void setEmployerToken(String employerToken) {
        this.employerToken = employerToken;
    }

    public String getEmployeeToken() {
        return employeeToken;
    }

    public void setEmployeeToken(String employeeToken) {
        this.employeeToken = employeeToken;
    }

    public String getEmployerName() {
        return employerName;
    }

    public void setEmployerName(String employerName) {
        this.employerName = employerName;
    }
}
