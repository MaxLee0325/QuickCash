package com.example.csci_3130_iteration1;

import com.example.csci_3130_iteration1.validator.JobPostValidator;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class JobPostValidatorUnitTest {

    private JobPostValidator validator;

    @Before
    public void setUp() {
        validator = new JobPostValidator();
    }

    @Test
    public void testEmptyJobTitle() {
        String result = validator.validateJobPost("", "A sample description", "Full-time", "60000", "City");
        assertEquals("The job title can not be empty.", result);
    }

    @Test
    public void testEmptyJobDescription() {
        String result = validator.validateJobPost("Job Title", "", "Full-time", "60000", "City");
        assertEquals("The job description can not be empty.", result);
    }

    @Test
    public void testInvalidJobType() {
        String result = validator.validateJobPost("Job Title", "Description", "Select a job type", "60000", "City");
        assertEquals("Choose a valid job type.", result);
    }

    @Test
    public void testEmptyJobLocation() {
        String result = validator.validateJobPost("Job Title", "Description", "Full-time", "60000", "");
        assertEquals("The location can not be empty.", result);
    }

    @Test
    public void testInvalidSalary() {
        String result = validator.validateJobPost("Job Title", "Description", "Full-time", "abc", "City");
        assertEquals("Please input a valid salary.", result);
    }

    @Test
    public void testValidJobPost() {
        String result = validator.validateJobPost("Job Title", "Description", "Full-time", "60000", "City");
        assertEquals("", result);
    }
}