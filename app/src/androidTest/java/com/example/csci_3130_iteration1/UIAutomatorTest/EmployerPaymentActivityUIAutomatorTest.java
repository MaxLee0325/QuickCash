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
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.csci_3130_iteration1.models.JobOffer;
import com.example.csci_3130_iteration1.ui.Employer.EmployerPaymentActivity;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class EmployerPaymentActivityUIAutomatorTest {

    private static final int LAUNCH_TIMEOUT = 5000;
    private UiDevice device;
    private final String packageName = "com.example.csci_3130_iteration1";

    @Before
    public void setUp() {
        device = UiDevice.getInstance(getInstrumentation());

        // Create test JobOffer
        JobOffer jobOffer = new JobOffer();
        jobOffer.setJobOfferId("test-id-123");
        jobOffer.setStatus("Unpaid");

        // Launch activity with test JobOffer
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = new Intent(context, EmployerPaymentActivity.class);
        intent.putExtra("jobOffer", jobOffer);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);

        // Wait for UI to load
        device.wait(Until.hasObject(By.res(packageName, "enterAmtET")), LAUNCH_TIMEOUT);
    }

    @Test
    public void testPaymentUIElementsDisplayed() {
        UiObject amountField = device.findObject(new UiSelector().resourceId(packageName + ":id/enterAmtET"));
        UiObject payNowButton = device.findObject(new UiSelector().resourceId(packageName + ":id/payNowBtn"));
        UiObject statusText = device.findObject(new UiSelector().resourceId(packageName + ":id/paymentStatusTV"));
        UiObject backButton = device.findObject(new UiSelector().resourceId(packageName + ":id/btnBack"));

        assertTrue("Amount field not found", amountField.exists());
        assertTrue("Pay Now button not found", payNowButton.exists());
        assertTrue("Payment status text not found", statusText.exists());
        assertTrue("Back button not found", backButton.exists());
    }

    @Test
    public void testBackButtonNavigation() throws Exception {
        UiObject backButton = device.findObject(new UiSelector().resourceId(packageName + ":id/btnBack"));

        // Click back button
        backButton.click();

        // Verify activity is finished (no longer visible)
        boolean activityClosed = device.wait(
                Until.gone(By.res(packageName, "enterAmtET")),
                LAUNCH_TIMEOUT
        );

        assertTrue("Activity should close after back button press", activityClosed);
    }
}