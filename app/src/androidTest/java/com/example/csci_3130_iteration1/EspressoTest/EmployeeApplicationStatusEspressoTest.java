package com.example.csci_3130_iteration1.EspressoTest;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.models.JobApplication;
import com.example.csci_3130_iteration1.models.JobOffer;
import com.example.csci_3130_iteration1.ui.Employee.ApplicationDetailsEmployeeView;
import com.example.csci_3130_iteration1.ui.Employee.JobOfferDetails;

import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

@RunWith(AndroidJUnit4.class)
public class EmployeeApplicationStatusEspressoTest {
    private JobApplication createDummyApplication(String status) {
        return new JobApplication(
                "job",
                "Alice",
                "employee@example.com",
                "Cover letter text",
                status,
                "app",
                "Software Engineer",
                "Full-time",
                "employer@example.com",
                "1234567890",
                "123 Main St",
                "A1A 1A1",
                true,
                3,
                "https://www.linkedin.com/in/alice",
                "Additional details",
                "Smith",
                "employee@example.com",
                "",
                "",
                "Employer Inc"
        );
    }

    private JobOffer createDummyOffer() {
        return new JobOffer(
                "offer1",
                "employer@example.com",
                "employee@example.com",
                "70000",
                "2025-05-01",
                "Offer Terms",
                "2025-12-31",
                "Full-time",
                "Software Engineer",
                "Alice",
                "Smith",
                "123 Office St",
                "employerToken",
                "",
                "app1"
        );
    }

    @Test
    public void testApplicationDetailsDisplay() {
        JobApplication dummyApp = createDummyApplication("Submitted");
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                ApplicationDetailsEmployeeView.class
        );
        intent.putExtra("jobApplication", dummyApp);
        ActivityScenario.launch(intent);

        onView(withId(R.id.jobTitle)).check(matches(withText("Software Engineer")));
        onView(withId(R.id.applicationStatus)).check(matches(withText("Submitted")));
        onView(withId(R.id.etFirstName)).check(matches(withText("Alice")));
        onView(withId(R.id.etEmail)).check(matches(withText("employer@example.com")));
    }

    @Test
    public void testAcceptOfferUpdatesStatus() {
        JobOffer dummyOffer = createDummyOffer();
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                JobOfferDetails.class
        );
        intent.putExtra("jobOffer", dummyOffer);
        ActivityScenario.launch(intent);

        onView(withId(R.id.acceptOffer)).perform(click());
        onView(withId(R.id.offer_Status)).check(matches(withText("Accepted")));
    }

    public class ToastMatcher extends TypeSafeMatcher<androidx.test.espresso.Root> {
        @Override
        public void describeTo(Description description) {
            description.appendText("is toast");
        }

        @Override
        public boolean matchesSafely(androidx.test.espresso.Root root) {
            int type = root.getWindowLayoutParams().get().type;
            return (type == android.view.WindowManager.LayoutParams.TYPE_TOAST);
        }
    }
}
