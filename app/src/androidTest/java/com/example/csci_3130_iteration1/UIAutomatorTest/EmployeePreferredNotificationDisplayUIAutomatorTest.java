package com.example.csci_3130_iteration1.UIAutomatorTest;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.csci_3130_iteration1.models.JobPost;
import com.example.csci_3130_iteration1.ui.Employee.JobDetailActivity;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class EmployeePreferredNotificationDisplayUIAutomatorTest {

    private static final String PACKAGE_NAME = "com.example.csci_3130_iteration1";
    private static final int TIMEOUT = 5000;
    private static final String TEST_JOB_ID = "test_job_notification";

    private UiDevice mDevice;
    private Context context;
    private JobPost testJob;

    @Before
    public void setUp() throws Exception {
        mDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        context = ApplicationProvider.getApplicationContext();

        testJob = new JobPost(
                "Job To Update 1742086320162",
                "Test job for preferred notification",
                "Full-time",
                "80000",
                "Halifax",
                "Familiarity with Android, Firebase",
                "Michael Scott",
                "test@employer.com",
                TEST_JOB_ID,
                "Apply via app"
        );
    }

    @Test
    public void testNotificationDisplayAndNavigation() throws Exception {
        mDevice.pressHome();
        Intent loginIntent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME);
        loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(loginIntent);
        mDevice.wait(Until.hasObject(By.text("Email")), TIMEOUT);
        UiObject emailBox = mDevice.findObject(new UiSelector().text("Email"));
        emailBox.setText("20210327www@gmail.com");
        UiObject passwordBox = mDevice.findObject(new UiSelector().text("Password"));
        passwordBox.setText("Wjy11111111");
        UiObject roleSpinner = mDevice.findObject(new UiSelector().text("Select your role"));
        roleSpinner.click();
        UiObject employeeOption = mDevice.findObject(new UiSelector().text("Employee"));
        employeeOption.click();
        UiObject loginBtn = mDevice.findObject(new UiSelector().text("Login"));
        loginBtn.click();
        mDevice.wait(Until.hasObject(By.text("Search Jobs")), TIMEOUT);
        Intent detailIntent = new Intent(context, JobDetailActivity.class);
        detailIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        detailIntent.putExtra("job", testJob);
        context.startActivity(detailIntent);
        Thread.sleep(2000);
        UiObject2 viewEmployerBtn = mDevice.findObject(By.textContains("View Employer"));
        assertNotNull("View Employer button not found by text", viewEmployerBtn);
        viewEmployerBtn.click();
        Thread.sleep(2000);
        UiObject2 addToPreferred = mDevice.findObject(By.res(PACKAGE_NAME, "btnAddToPreferred"));
        assertNotNull("Add to Preferred button not found", addToPreferred);
        addToPreferred.click();
        Thread.sleep(1000);
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("JobPosts")
                .child(TEST_JOB_ID);
        ref.setValue(testJob);
        Thread.sleep(3000);
        mDevice.openNotification();
        mDevice.wait(Until.hasObject(By.textContains("New Preferred Job:")), TIMEOUT);
        UiObject2 notification = mDevice.findObject(By.textContains("New Preferred Job:"));
        assertNotNull("Notification not found", notification);
        notification.click();
        mDevice.wait(Until.hasObject(By.res(PACKAGE_NAME, "detailJobTitle")), TIMEOUT);
        UiObject2 jobTitle = mDevice.findObject(By.res(PACKAGE_NAME, "detailJobTitle"));
        assertNotNull("Job detail not displayed after notification", jobTitle);
        assertTrue("Job title not correct", jobTitle.getText().contains("Job To Update"));
    }
}

