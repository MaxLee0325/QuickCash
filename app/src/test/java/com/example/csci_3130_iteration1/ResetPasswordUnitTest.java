package com.example.csci_3130_iteration1;

import org.junit.Assert;
import org.junit.Test;

public class ResetPasswordUnitTest {
    public boolean isEmptyEmail(String email) {
        return email == null || email.trim().isEmpty();
    }
    public boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    @Test
    public void checkIfEmailIsEmpty() {
        Assert.assertTrue("An empty string should be determined as a mailbox using a registered mailbox.", isEmptyEmail(""));
    }

    @Test
    public void checkIfEmailIsValid() {
        Assert.assertTrue("Valid mailboxes", isValidEmail("20210327www@gmail.com"));
    }

    @Test
    public void checkIfEmailIsNotValid() {
        Assert.assertFalse("Invalid mailboxes", isValidEmail("invalid_email"));
    }
}