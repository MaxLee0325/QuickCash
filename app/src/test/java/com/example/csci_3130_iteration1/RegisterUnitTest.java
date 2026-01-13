package com.example.csci_3130_iteration1;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.csci_3130_iteration1.validator.CredentialValidator;

public class RegisterUnitTest {

    CredentialValidator validator;

    @Before
    public void setup() {
        validator = new CredentialValidator();
    }

    @Test
    public void checkIfUserNameIsEmpty() {
        Assert.assertTrue(validator.isEmptyUserName(""));
    }

    @Test
    public void checkIfUserNameIsValid() {
        assertTrue(validator.isValidUserName("XiJinPing"));
    }

    @Test
    public void checkIfPhoneNumberIsEmpty() {
        Assert.assertTrue(validator.isEmptyPhoneNumber(""));
    }

    @Test
    public void checkIfPhoneNumberIsValid() {
        assertTrue(validator.isValidPhoneNumber("7828828667"));
    }

    @Test
    public void checkIfPhoneNumberIsNotValid() {
        assertFalse(validator.isValidPhoneNumber("78288286"));
        assertFalse(validator.isEmptyPhoneNumber("abc1234567"));
    }

    @Test
    public void checkIfEmailIsEmpty() {
        Assert.assertTrue(validator.isEmptyEmailAddress(""));
    }

    @Test
    public void checkIfEmailIsValid() {
        assertTrue(validator.isValidEmailAddress("abc123@dal.ca"));
    }

    @Test
    public void checkIfEmailIsNotValid() {
        assertFalse(validator.isValidEmailAddress("abc.123dal.ca"));
        assertFalse(validator.isValidEmailAddress("abc123@dal..ca"));
        assertFalse(validator.isValidEmailAddress("abc123@.dal.ca"));
        assertFalse(validator.isValidEmailAddress("abc123@dal"));
        assertFalse(validator.isValidEmailAddress("@dal.ca"));
    }

    @Test
    public void checkIfPasswordIsValid() {
        assertTrue(validator.isValidPassword("Li12345678"));
    }

    @Test
    public void checkIfPasswordIsNotValid() {
        assertFalse(validator.isValidPassword("li12345678"));
        assertFalse(validator.isValidPassword("LI12345678"));
        assertFalse(validator.isValidPassword("12345678"));
        assertFalse(validator.isValidPassword("Li123"));
    }

    @Test
    public void checkIfRoleIsValid() {
        assertTrue(validator.isValidRole("Employer"));
        assertTrue(validator.isValidRole("Employee"));
    }

    @Test
    public void checkIfRoleIsNotValid() {
        assertFalse(validator.isValidRole("Select your role"));
    }

}
