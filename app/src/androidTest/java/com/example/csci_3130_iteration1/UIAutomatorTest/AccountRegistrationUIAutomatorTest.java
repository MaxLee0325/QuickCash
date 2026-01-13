package com.example.csci_3130_iteration1.UIAutomatorTest;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

public class AccountRegistrationUIAutomatorTest {

    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "com.example.csci_3130_iteration1";
    private UiDevice device;

    @Before
    public void setup() {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent registerIntent = new Intent(Intent.ACTION_MAIN);
        registerIntent.setClassName(context, "com.example.csci_3130_iteration1.ui.Account.Register"); // Replace with your actual package and activity name
        registerIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(registerIntent);
        device.wait(Until.hasObject(By.pkg("com.example.app").depth(0)), LAUNCH_TIMEOUT);
    }

    @Test
    public void checkIfLandingPageIsDisplayed() {
        UiObject userNameBox = device.findObject(new UiSelector().text("User Name"));
        assertTrue(userNameBox.exists());
        UiObject phoneNumberBox = device.findObject(new UiSelector().text("Phone Number"));
        assertTrue(phoneNumberBox.exists());
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        assertTrue(emailBox.exists());
        UiObject passwordBox = device.findObject(new UiSelector().text("Password"));
        assertTrue(passwordBox.exists());
        UiObject roleSpinner = device.findObject(new UiSelector().text("Select your role"));
        assertTrue(roleSpinner.exists());
        UiObject registerButton = device.findObject(new UiSelector().textContains("Register"));
        assertTrue(registerButton.exists());
    }
}
