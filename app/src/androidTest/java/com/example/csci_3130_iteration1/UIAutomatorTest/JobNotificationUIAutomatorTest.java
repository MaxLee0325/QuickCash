package com.example.csci_3130_iteration1.UIAutomatorTest;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.*;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.RemoteException;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.Until;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.models.JobPost;
import com.example.csci_3130_iteration1.ui.Employee.JobDetailActivity;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.Serializable;
import java.util.Random;

@RunWith(AndroidJUnit4.class)
public class JobNotificationUIAutomatorTest {

    private static final String TEST_JOB_ID = "test_job_us10";
    private static final int TIMEOUT = 8000;
    private UiDevice device;
    private Context context;
    private JobPost testJob;

    @Before
    public void setUp() throws RemoteException {
        context = ApplicationProvider.getApplicationContext();
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());

        if (!device.isScreenOn()) device.wakeUp();
        device.pressHome();

        testJob = new JobPost(
                "Software Engineer",
                "Auto test job",
                "Full-time",
                "80000",
                "Halifax",
                "Relevant info",
                "Bot",
                "bot@example.com",
                TEST_JOB_ID,
                "Apply within"
        );
    }

    @Test
    public void testUS10() throws Exception {
        // Step 1: Simulate user marks job as preferred via UI (Espresso)
        Intent intent = new Intent(context, JobDetailActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra("job", testJob);
        context.startActivity(intent);

        // Click the "Mark as Preferred" button
        Thread.sleep(1000); // Wait for UI to appear
        onView(withId(R.id.btnMarkPreferred)).perform(click());

        // Step 2: Insert matching job to Firebase (simulate employer posting new job)
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("JobPosts").child(TEST_JOB_ID);
        ref.setValue(testJob);

        // Step 3: Wait and interact with notification (UIAutomator)
        Thread.sleep(1000);
        device.openNotification();

        device.wait(Until.hasObject(By.textContains("New Preferred Job: Software Engineer")), TIMEOUT);

        if (device.hasObject(By.textContains("New Preferred Job: Software Engineer"))) {

            device.findObject(By.textContains("New Preferred Job: Software Engineer")).click();

            device.wait(Until.hasObject(By.res("com.example.csci_3130_iteration1:id/detailJobTitle")), TIMEOUT);

            assertTrue(device.hasObject(By.res("com.example.csci_3130_iteration1:id/detailJobTitle")));
        }
    }

    @After
    public void tearDown() {
        FirebaseDatabase.getInstance().getReference("JobPosts").child(TEST_JOB_ID).removeValue();
    }
}
