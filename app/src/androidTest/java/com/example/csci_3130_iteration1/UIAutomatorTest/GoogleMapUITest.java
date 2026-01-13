package com.example.csci_3130_iteration1.UIAutomatorTest;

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

import android.app.UiAutomation;
import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.csci_3130_iteration1.R;

import org.junit.Before;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class GoogleMapUITest {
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

    /** Test Case 1: Ensure jobs appear on Google Maps */
    @Test
    public void testShowJobsOnMap() throws UiObjectNotFoundException, InterruptedException {
        // Click Search button
        onView(withId(R.id.btnSearch)).perform(click());
        device.wait(Until.hasObject(By.text("VIEW ON MAP")), TIMEOUT);
        // Click "View on Map"
        UiObject mapButton = device.findObject(new UiSelector().text("VIEW ON MAP"));
        mapButton.clickAndWaitForNewWindow();

        // Verify map is displayed
        UiObject mapView = device.findObject(new UiSelector().resourceId(APP_PACKAGE + ":id/map_view"));
        TimeUnit.SECONDS.sleep(5);
        assertTrue("Map should be displayed", mapView.exists());

        // Check that at least one job marker exists
        List<UiObject2> jobMarkers = device.findObjects(By.clickable(true));
        assertTrue("At least one job marker should be displayed", jobMarkers.size() > 0);
    }

    /** Test Case 2: Click on a job marker to see job details */
    @Test
    public void testClickJobMarker() throws UiObjectNotFoundException {
        // Click Search button
        onView(withId(R.id.btnSearch)).perform(click());
        device.wait(Until.hasObject(By.text("VIEW ON MAP")), TIMEOUT);

        // Navigate to map view
        UiObject mapButton = device.findObject(new UiSelector().text("VIEW ON MAP"));
        mapButton.clickAndWaitForNewWindow();

        // Click on the first job marker
        List<UiObject2> jobMarkers = device.findObjects(By.clickable(true));
        assertTrue("At least one job marker should be available", jobMarkers.size() > 0);
        jobMarkers.get(0).click();

        // Verify job details appear
        UiObject2 jobSnippet = device.wait(Until.findObject(By.descContains("Job")), 5000);
        assertTrue("Job snippet should be displayed after clicking a marker", jobSnippet != null);
    }

    /** Test Case 3: Verify behavior when no jobs are found */
    @Test
    public void testNoJobsFoundMessage() throws UiObjectNotFoundException, IOException {
        UiAutomation uiAutomation = InstrumentationRegistry.getInstrumentation().getUiAutomation();

        // Search for a job that doesn't exist
        UiObject searchBox = device.findObject(new UiSelector().resourceId(APP_PACKAGE + ":id/etLocation"));
        searchBox.setText("Non-existent Job");

        UiObject searchButton = device.findObject(new UiSelector().text("Search"));
        searchButton.click();

        // Click "View on Map"
        UiObject mapButton = device.findObject(new UiSelector().text("VIEW ON MAP"));
        assertTrue("View on Map button should be available", mapButton.waitForExists(5000));
        mapButton.clickAndWaitForNewWindow();

        // Read Logcat output to check for Toast message
        Process process = Runtime.getRuntime().exec("logcat -d | grep ToastTest");
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        String line;
        boolean toastFound = false;

        while ((line = bufferedReader.readLine()) != null) {
            if (line.contains("Displayed Toast: Job not found")) {
                toastFound = true;
                break;
            }
        }

        assertTrue("Toast message should appear", toastFound);
    }
}
