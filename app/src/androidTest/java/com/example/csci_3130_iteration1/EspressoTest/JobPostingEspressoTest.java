package com.example.csci_3130_iteration1.EspressoTest;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.Intents.init;
import static androidx.test.espresso.intent.Intents.release;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.ui.Employer.JobPosting;
import com.example.csci_3130_iteration1.ui.Employer.MyJobPostings;

import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class JobPostingEspressoTest {

    @Before
    public void setup() {
        ActivityScenario.launch(JobPosting.class);
    }

    @Test
    public void testEmptyJobPostInputs() {
        ActivityScenario.launch(JobPosting.class);
        onView(withId(R.id.jobPostButton)).perform(click());
        onView(withId(R.id.jobPostStatusLabel)).check(matches(withText("The job title can not be empty.")));
    }

    @Test
    public void testSuccessfulJobPost() {
        onView(withId(R.id.jobTitle)).perform(typeText("Software Engineer"), closeSoftKeyboard());
        onView(withId(R.id.jobDescription)).perform(typeText("Develop Android applications"), closeSoftKeyboard());
        onView(withId(R.id.jobLocation)).perform(typeText("Vancouver"), closeSoftKeyboard());
        onView(withId(R.id.jobOtherInfo)).perform(typeText("Java experience required"), closeSoftKeyboard());
        onView(withId(R.id.jobSalary)).perform(typeText("90"), closeSoftKeyboard());
        onView(withId(R.id.jobInstructions)).perform(typeText("Apply on official website"), closeSoftKeyboard());
        onView(withId(R.id.jobTypeSpinner)).perform(click());
        onData(Matchers.allOf(Matchers.is(Matchers.instanceOf(String.class)), Matchers.is("Full-time"))).perform(click());
        init();
        onView(withId(R.id.jobPostButton)).perform(click());
        intended(hasComponent(MyJobPostings.class.getName()));
        release();
    }

    @Test
    public void testJobPostValidationError() {
        onView(withId(R.id.jobTitle)).perform(typeText(""), closeSoftKeyboard());
        onView(withId(R.id.jobDescription)).perform(typeText("Job description sample"), closeSoftKeyboard());
        onView(withId(R.id.jobLocation)).perform(typeText("Vancouver"), closeSoftKeyboard());
        onView(withId(R.id.jobOtherInfo)).perform(typeText("Additional info"), closeSoftKeyboard());
        onView(withId(R.id.jobSalary)).perform(typeText("abc"), closeSoftKeyboard());
        onView(withId(R.id.jobInstructions)).perform(typeText("Apply via email"), closeSoftKeyboard());
        onView(withId(R.id.jobTypeSpinner)).perform(click());
        onData(Matchers.allOf(Matchers.is(Matchers.instanceOf(String.class)), Matchers.is("Select a job type"))).perform(click());
        onView(withId(R.id.jobPostButton)).perform(click());
        onView(withId(R.id.jobPostStatusLabel)).check(matches(withText("The job title can not be empty.")));
    }
}