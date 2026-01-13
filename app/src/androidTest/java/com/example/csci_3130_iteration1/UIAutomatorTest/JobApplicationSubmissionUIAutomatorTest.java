package com.example.csci_3130_iteration1.UIAutomatorTest;

import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiSelector;

import org.junit.Before;
import org.junit.Test;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.assertTrue;
import android.content.Context;
import android.content.Intent;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.Until;
import com.example.csci_3130_iteration1.R;
import java.io.IOException;

public class JobApplicationSubmissionUIAutomatorTest {

    private static final String APP_PACKAGE = "com.example.csci_3130_iteration1";
    private static final int TIMEOUT = 5000;
    private UiDevice device;

    @Before
    public void setup() throws UiObjectNotFoundException, IOException {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();

        // Create an intent to launch JobSearchActivity directly
        Intent jobSearchIntent = new Intent();
        jobSearchIntent.setClassName(APP_PACKAGE, APP_PACKAGE + ".ui.JobSearchActivity");
        jobSearchIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(jobSearchIntent);

        // Wait for the JobSearchActivity to load
        device.wait(Until.hasObject(By.pkg(APP_PACKAGE).depth(0)), TIMEOUT);
    }


    @Test
    public void checkIfLandingPageIsDisplayed() {
        // Click Search Jobs
        onView(withId(R.id.btnSearch)).perform(click());
        device.wait(Until.hasObject(By.res(APP_PACKAGE, "recyclerViewJobs")), TIMEOUT);

        // Click into a job
        onView(withId(R.id.recyclerViewJobs)).perform(click());
        device.wait(Until.hasObject(By.res(APP_PACKAGE, "btnSubmit")), TIMEOUT);

        // Click apply on a job
        onView(withId(R.id.applyButton)).perform(click());
        device.wait(Until.hasObject(By.res(APP_PACKAGE, "btnSubmit")), TIMEOUT);

        UiObject firstNameBox = device.findObject(new UiSelector().text("First Name"));
        assertTrue(firstNameBox.exists());
        UiObject lastNameBox = device.findObject(new UiSelector().text("Last Name"));
        assertTrue(lastNameBox.exists());
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        assertTrue(emailBox.exists());
        UiObject contactBox = device.findObject(new UiSelector().text("Contact Number"));
        assertTrue(contactBox.exists());
        UiObject addressBox = device.findObject(new UiSelector().text("Address"));
        assertTrue(addressBox.exists());
        UiObject zipCodeBox = device.findObject(new UiSelector().textContains("Zipcode"));
        assertTrue(zipCodeBox.exists());
        UiObject eligibilityBox = device.findObject(new UiSelector().textContains("eligible"));
        assertTrue(eligibilityBox.exists());
        UiObject workExperienceBox = device.findObject(new UiSelector().text("Number of years"));
        assertTrue(workExperienceBox.exists());
        UiObject linkedInBox = device.findObject(new UiSelector().text("LinkedIn profile"));
        assertTrue(linkedInBox.exists());
        UiObject coverLetterBox = device.findObject(new UiSelector().text("Cover Letter"));
        assertTrue(coverLetterBox.exists());
        UiObject additionalDetailsBox = device.findObject(new UiSelector().text("Additional Details"));
        assertTrue(additionalDetailsBox.exists());
    }
}
