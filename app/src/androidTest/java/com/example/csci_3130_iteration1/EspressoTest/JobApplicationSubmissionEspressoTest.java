package com.example.csci_3130_iteration1.EspressoTest;

import androidx.test.espresso.Espresso;
import androidx.test.espresso.action.ViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import org.junit.Rule;
import org.junit.Test;

import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.ui.Employee.JobApplicationSubmission;

public class JobApplicationSubmissionEspressoTest {

    @Rule
    public ActivityScenarioRule<JobApplicationSubmission> activityRule =
            new ActivityScenarioRule<>(JobApplicationSubmission.class);

    @Test
    public void testFormFieldsVisible() {
        Espresso.onView(withId(R.id.etFirstName)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.etLastName)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.etEmail)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.etZipcode)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.btnSubmit)).perform(scrollTo());
        Espresso.onView(withId(R.id.btnSubmit)).check(matches(isDisplayed()));
    }


    @Test
    public void testInvalidEmailShowsError() {
        Espresso.onView(withId(R.id.etFirstName)).perform(ViewActions.typeText("John"), closeSoftKeyboard());
        Espresso.onView(withId(R.id.etLastName)).perform(ViewActions.typeText("Doe"), closeSoftKeyboard());
        Espresso.onView(withId(R.id.etEmail)).perform(ViewActions.typeText("invalid-email"), closeSoftKeyboard());
        Espresso.onView(withId(R.id.etContactNumber)).perform(ViewActions.typeText("1234567890"), closeSoftKeyboard());
        Espresso.onView(withId(R.id.etAddress)).perform(ViewActions.typeText("123 Street"), closeSoftKeyboard());
        Espresso.onView(withId(R.id.etZipcode)).perform(ViewActions.typeText("A1A 1A1"), closeSoftKeyboard());
        Espresso.onView(withId(R.id.etWorkExperience)).perform(ViewActions.typeText("3"), closeSoftKeyboard());
        Espresso.onView(withId(R.id.switchEligibility)).perform(click());
        Espresso.onView(withId(R.id.btnSubmit)).perform(scrollTo());
        Espresso.onView(withId(R.id.btnSubmit)).perform(click());

        Espresso.onView(withId(R.id.etEmail)).check(matches(hasErrorText("Enter a valid Email!")));
    }

    @Test
    public void testInvalidZipcodeShowsError() {
        Espresso.onView(withId(R.id.etFirstName)).perform(ViewActions.typeText("John"), closeSoftKeyboard());
        Espresso.onView(withId(R.id.etLastName)).perform(ViewActions.typeText("Doe"), closeSoftKeyboard());
        Espresso.onView(withId(R.id.etEmail)).perform(ViewActions.typeText("john@example.com"), closeSoftKeyboard());
        Espresso.onView(withId(R.id.etContactNumber)).perform(ViewActions.typeText("1234567890"), closeSoftKeyboard());
        Espresso.onView(withId(R.id.etAddress)).perform(ViewActions.typeText("123 Street"), closeSoftKeyboard());
        Espresso.onView(withId(R.id.etZipcode)).perform(ViewActions.typeText("123456"), closeSoftKeyboard());
        Espresso.onView(withId(R.id.etWorkExperience)).perform(ViewActions.typeText("3"), closeSoftKeyboard());
        Espresso.onView(withId(R.id.switchEligibility)).perform(click());
        Espresso.onView(withId(R.id.btnSubmit)).perform(scrollTo());
        Espresso.onView(withId(R.id.btnSubmit)).perform(click());

        Espresso.onView(withId(R.id.etZipcode)).check(matches(hasErrorText("Enter a valid Canadian Postal Code (e.g., A1A 1A1)!")));
    }
}
