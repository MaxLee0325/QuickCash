package com.example.csci_3130_iteration1.UIAutomatorTest;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.uiautomator.*;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class EmployeeApplicationUIAutomatorTest {

    private static final int TIMEOUT = 5000;
    private static final String APP_PACKAGE = "com.example.csci_3130_iteration1";
    private UiDevice device;

    @Before
    public void setup() throws UiObjectNotFoundException {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(APP_PACKAGE);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
        device.wait(Until.hasObject(By.text("Email")), TIMEOUT);
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        emailBox.setText("20210327www@gmail.com");
        UiObject passwordBox = device.findObject(new UiSelector().text("Password"));
        passwordBox.setText("Wjy11111111");
        UiObject roleSpinner = device.findObject(new UiSelector().text("Select your role"));
        roleSpinner.click();
        UiObject employeeOption = device.findObject(new UiSelector().text("Employee"));
        employeeOption.click();
        UiObject loginBtn = device.findObject(new UiSelector().text("Login"));
        loginBtn.click();
        device.wait(Until.hasObject(By.text("Search Jobs")), TIMEOUT);
    }

    @Test
    public void testApplicationStatusDisplaysCheckOffer() throws UiObjectNotFoundException {
        UiObject backBtn = device.findObject(new UiSelector().textContains("Back"));
        if (backBtn.exists()) {
            backBtn.click();
            device.wait(Until.hasObject(By.text("Application Status")), TIMEOUT);
        }
        UiObject statusButton = device.findObject(new UiSelector().text("Application Status"));
        statusButton.clickAndWaitForNewWindow();
        UiObject appItem = device.findObject(new UiSelector().textContains("US12_Test"));
        appItem.clickAndWaitForNewWindow();
        UiObject checkOfferButton = device.findObject(new UiSelector().text("Check Job Offer"));
        assertTrue("Check Job Offer button should be visible", checkOfferButton.exists());
    }
}
