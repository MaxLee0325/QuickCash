package com.example.csci_3130_iteration1.EspressoTest;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.matcher.ViewMatchers.Visibility;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.models.JobApplication;
import com.example.csci_3130_iteration1.ui.Employer.ApplicationDetailsEmployerView;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.Serializable;

@RunWith(AndroidJUnit4.class)
public class ApplicationDetailsEspressoTest {

    // Helper method to create a dummy JobApplication.
    private JobApplication createDummyApplication() {
        JobApplication app = new JobApplication();
        // Set dummy data
        app.setApplicationId("app1");
        app.setJobTitle("Software Engineer");
        app.setJobType("Full Time");
        app.setApplicantFirstName("John");
        app.setApplicantLastName("Doe");
        app.setEmployerEmail("john.doe@example.com");
        app.setApplicantPhone("1234567890");
        app.setApplicantAddress("123 Main St");
        app.setApplicantZipCode("12345");
        app.setEligibleToWork(true);
        app.setYearsOfExperience(5);
        app.setStatus("Received");
        app.setLinkedInUrl("https://www.linkedin.com/in/johndoe");
        app.setCoverLetter("Cover letter content here");
        app.setAdditionalDetails("Some additional details");
        return app;
    }

    /**
     * Test that when the application is in the initial "Received" state, the "Initiate Contact"
     * button is hidden.
     */
    @Test
    public void testContactNotVisible() {
        JobApplication app = createDummyApplication();
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ApplicationDetailsEmployerView.class);
        intent.putExtra("jobApplication", (Serializable) app);

        try (ActivityScenario<ApplicationDetailsEmployerView> scenario = ActivityScenario.launch(intent)) {
            onView(withId(R.id.initiateContact))
                    .check(matches(withEffectiveVisibility(Visibility.GONE)));
        }
    }

    /**
     * Test that if the application status is "Shortlisted", the "Initiate Contact" button is visible.
     */
    @Test
    public void testContactVisibleWhenShortlisted() {
        JobApplication app = createDummyApplication();
        app.setStatus("Shortlisted");
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ApplicationDetailsEmployerView.class);
        intent.putExtra("jobApplication", (Serializable) app);

        try (ActivityScenario<ApplicationDetailsEmployerView> scenario = ActivityScenario.launch(intent)) {
            onView(withId(R.id.initiateContact))
                    .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
        }
    }

    /**
     * Test that clicking the "Shortlist" button updates the application status to "Shortlisted"
     * and then the "Initiate Contact" button becomes visible.
     */
    @Test
    public void testShortlistButton() {
        JobApplication app = createDummyApplication();
        // initial status is "Received"
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ApplicationDetailsEmployerView.class);
        intent.putExtra("jobApplication", (Serializable) app);

        try (ActivityScenario<ApplicationDetailsEmployerView> scenario = ActivityScenario.launch(intent)) {
            // Verify initial state: initiateContact is hidden.
            onView(withId(R.id.initiateContact))
                    .check(matches(withEffectiveVisibility(Visibility.GONE)));

            // Click the Shortlist button.
            onView(withId(R.id.shortListButton)).perform(click());

            // The activity is expected to restart with updated status. Verify initiateContact is visible.
            onView(withId(R.id.initiateContact))
                    .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
        }
    }

    /**
     * Test that clicking the "Reject" button updates the status to "Rejected" so that the
     * "Initiate Contact" button remains hidden.
     */
    @Test
    public void testRejectButton() {
        JobApplication app = createDummyApplication();
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ApplicationDetailsEmployerView.class);
        intent.putExtra("jobApplication", (Serializable) app);

        try (ActivityScenario<ApplicationDetailsEmployerView> scenario = ActivityScenario.launch(intent)) {
            // Click the Reject button.
            onView(withId(R.id.rejectButton)).perform(click());

            // Since status becomes "Rejected", the initiateContact button should remain hidden.
            onView(withId(R.id.initiateContact))
                    .check(matches(withEffectiveVisibility(Visibility.GONE)));
        }
    }

    /**
     * Test that clicking the "Initiate Contact" button when the application status is "Shortlisted"
     * opens an options dialog with "Choose an option", "Email", "Phone", and "Customize Offer".
     */
    @Test
    public void testContactOptionsDialog() {
        JobApplication app = createDummyApplication();
        app.setStatus("Shortlisted");
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ApplicationDetailsEmployerView.class);
        intent.putExtra("jobApplication", (Serializable) app);

        try (ActivityScenario<ApplicationDetailsEmployerView> scenario = ActivityScenario.launch(intent)) {
            // Click the Initiate Contact button.
            onView(withId(R.id.initiateContact)).perform(click());

            // Verify that the AlertDialog appears with the expected options.
            onView(withText("Choose an option")).check(matches(isDisplayed()));
            onView(withText("Email")).check(matches(isDisplayed()));
            onView(withText("Phone")).check(matches(isDisplayed()));
            onView(withText("Customize Offer")).check(matches(isDisplayed()));
        }
    }
}
