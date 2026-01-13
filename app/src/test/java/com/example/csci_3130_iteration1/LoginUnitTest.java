package com.example.csci_3130_iteration1;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

import com.example.csci_3130_iteration1.validator.CredentialValidator;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class LoginUnitTest {

    CredentialValidator validator;

    @Before
    public void setup() {
        validator = new CredentialValidator();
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
    }

    @Test
    public void checkIfEmailIsNotFromDAL() {
        assertTrue(validator.isDALEmailAddress("abc.123@dal.ca"));
        assertFalse(validator.isDALEmailAddress("abc.123@usask.ca"));
    }

    //at least one lower, upper, digit and at least 8 characters long
    @Test
    public void checkIfPasswordIsValid() {
        assertTrue(validator.isValidPassword("Li12345678"));
    }

    @Test
    public void checkIfPasswordIsNotValid() {
        assertFalse(validator.isValidPassword("pa!1223"));
    }

    @Test
    public void checkIfRoleIsValid() {
        assertTrue(validator.isValidRole("Buyer"));
    }

    @Test
    public void checkIfRoleIsNotValid() {
        assertFalse(validator.isValidRole("Select your role"));
    }

}