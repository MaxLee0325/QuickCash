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
public class EmployeeApplicationUIAutomatorTestTwo {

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
    public void testMyJobOffersDisplaysAcceptOffer() throws UiObjectNotFoundException {
        UiObject backBtn = device.findObject(new UiSelector().textContains("Back"));
        if (backBtn.exists()) {
            backBtn.click();
            device.wait(Until.hasObject(By.text("My Job Offers")), TIMEOUT);
        }
        UiObject myOffersBtn = device.findObject(new UiSelector().text("My Job Offers"));
        myOffersBtn.clickAndWaitForNewWindow();
        UiObject offersTitle = device.findObject(new UiSelector().textContains("Received Offers"));
        assertTrue("Should navigate to Received Offers page", offersTitle.exists());
        UiObject offerItem = device.findObject(new UiSelector().textContains("US12_Test"));
        offerItem.clickAndWaitForNewWindow();
        UiObject acceptOfferBtn = device.findObject(new UiSelector().text("Accept Offer"));
        assertTrue("Accept Offer button should be visible", acceptOfferBtn.exists());
    }
}
