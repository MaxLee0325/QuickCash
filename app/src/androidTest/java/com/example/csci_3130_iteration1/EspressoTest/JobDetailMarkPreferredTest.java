package com.example.csci_3130_iteration1.EspressoTest;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.models.JobPost;
import com.example.csci_3130_iteration1.ui.Employee.JobDetailActivity;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class JobDetailMarkPreferredTest {
    SharedPreferences prefs;
    @Before
    public void launchActivityWithJob() {
        JobPost mockJob = new JobPost(
                "Software Engineer",
                "Build great apps",
                "Full-time",
                "90000",
                "Halifax",
                "Relevant info",
                "Alice",
                "alice@dal.ca",
                "job123",
                "Apply online please"
        );

        prefs = ApplicationProvider.getApplicationContext()
                .getSharedPreferences("UserInfo", Context.MODE_PRIVATE);
        prefs.edit().putString("email", "asd@dal.ca").apply();

        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), JobDetailActivity.class);
        intent.putExtra("job", mockJob);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ActivityScenario.launch(intent);
    }

    @Test
    public void testMarkAsPreferredButtonIsClickable() throws InterruptedException {
        Thread.sleep(1000);
        onView(withId(R.id.btnMarkPreferred)).check(matches(isDisplayed()));
        onView(withId(R.id.btnMarkPreferred)).perform(click());
    }
}
