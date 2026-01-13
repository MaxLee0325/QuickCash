package com.example.csci_3130_iteration1.models;

import java.io.Serializable;

public class JobOffer implements Serializable {
    private String jobOfferId; // Add this field
    private String employerEmail;
    private String candidateEmail;
    private String salary;
    private String startDate;
    private String status;
    private String endDate;
    private String terms;
    private String jobType;
    private String jobTitle;
    private String candidate_firstName;
    private String candidate_lastName;
    private String workAddress;
    private String employerToken;
    private String employeeToken;
    private String paymentId;
    private String applicationId;
    private String employersRating, employeesRating;

    // Default constructor for Firebase
    public JobOffer() {}

    // Constructor
    public JobOffer(String jobOfferId, String employerEmail, String candidateEmail, String salary, String startDate, String terms, String endDate, String jobType, String jobTitle, String candidate_firstName, String candidate_lastName, String workAddress, String employerToken, String employeeToken, String applicationId) {
        this.jobOfferId = jobOfferId;
        this.employerEmail = employerEmail;
        this.candidateEmail = candidateEmail;
        this.salary = salary;
        this.startDate = startDate;
        this.terms = terms;
        this.status = "pending";
        this.endDate = endDate;
        this.jobType = jobType;
        this.jobTitle = jobTitle;
        this.candidate_firstName = candidate_firstName;
        this.candidate_lastName = candidate_lastName;
        this.workAddress = workAddress;
        this.employerToken = employerToken;
        this.employeeToken = "";
        this.applicationId = applicationId;
        this.paymentId = "";
    }

    // Getters and Setters
    public String getJobOfferId() { return jobOfferId; }
    public void setJobOfferId(String jobOfferId) { this.jobOfferId = jobOfferId; }

    public String getEmployerEmail() { return employerEmail; }
    public void setEmployerEmail(String employerEmail) { this.employerEmail = employerEmail; }

    public String getCandidateEmail() { return candidateEmail; }
    public void setCandidateEmail(String candidateEmail) { this.candidateEmail = candidateEmail; }

    public String getSalary() { return salary; }
    public void setSalary(String salary) { this.salary = salary; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getTerms() { return terms; }
    public void setTerms(String terms) { this.terms = terms; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getJobType() {
        return jobType;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getCandidate_firstName() {
        return candidate_firstName;
    }

    public void setCandidate_firstName(String candidate_firstName) {
        this.candidate_firstName = candidate_firstName;
    }

    public String getCandidate_lastName() {
        return candidate_lastName;
    }

    public void setCandidate_lastName(String candidate_lastName) {
        this.candidate_lastName = candidate_lastName;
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

    public String getWorkAddress() {
        return workAddress;
    }

    public void setWorkAddress(String workAddress) {
        this.workAddress = workAddress;
    }

    public String getPaymentId() { return paymentId; }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }

    public String getEmployersRating() {
        return employersRating;
    }

    public void setEmployersRating(String employersRating) {
        this.employersRating = employersRating;
    }

    public String getEmployeesRating() {
        return employeesRating;
    }

    public void setEmployeesRating(String employeesRating) {
        this.employeesRating = employeesRating;
    }
}
