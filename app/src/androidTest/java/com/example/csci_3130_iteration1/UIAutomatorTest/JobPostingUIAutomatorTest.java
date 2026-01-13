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

import com.example.csci_3130_iteration1.ui.Employer.JobPosting;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class JobPostingUIAutomatorTest {

    private static final int LAUNCH_TIMEOUT = 5000;
    private UiDevice device;
    private final String packageName = "com.example.csci_3130_iteration1";

    @Before
    public void setUp() {

        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = new Intent(context, JobPosting.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
        device.wait(Until.hasObject(By.res(packageName, "jobTitle")), LAUNCH_TIMEOUT);
    }

    @Test
    public void testJobPostingFieldsDisplayed() {
        UiObject jobTitleField = device.findObject(new UiSelector().resourceId(packageName + ":id/jobTitle"));
        UiObject jobDescriptionField = device.findObject(new UiSelector().resourceId(packageName + ":id/jobDescription"));
        UiObject jobLocationField = device.findObject(new UiSelector().resourceId(packageName + ":id/jobLocation"));
        UiObject jobOtherInfoField = device.findObject(new UiSelector().resourceId(packageName + ":id/jobOtherInfo"));
        UiObject jobSalaryField = device.findObject(new UiSelector().resourceId(packageName + ":id/jobSalary"));
        UiObject jobInstructionsField = device.findObject(new UiSelector().resourceId(packageName + ":id/jobInstructions"));
        UiObject jobTypeSpinner = device.findObject(new UiSelector().resourceId(packageName + ":id/jobTypeSpinner"));
        UiObject jobPostButton = device.findObject(new UiSelector().resourceId(packageName + ":id/jobPostButton"));
        assertTrue("Job title field not found", jobTitleField.exists());
        assertTrue("Job description field not found", jobDescriptionField.exists());
        assertTrue("Job location field not found", jobLocationField.exists());
        assertTrue("Job other info field not found", jobOtherInfoField.exists());
        assertTrue("Job salary field not found", jobSalaryField.exists());
        assertTrue("Job instructions field not found", jobInstructionsField.exists());
        assertTrue("Job type spinner not found", jobTypeSpinner.exists());
        assertTrue("Job post button not found", jobPostButton.exists());
    }
}
