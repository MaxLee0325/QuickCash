package com.example.csci_3130_iteration1.EspressoTest;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Intent;
import androidx.test.espresso.intent.Intents;
import androidx.test.espresso.intent.matcher.IntentMatchers;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.rule.ActivityTestRule;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.models.JobPost;
import com.example.csci_3130_iteration1.ui.Employee.JobDetailActivity;
import com.example.csci_3130_iteration1.ui.Employee.JobApplicationSubmission;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class JobDetailEspressoTest {
    private static final String TEST_JOB_ID = "job1";  // 选择 VirtualJobDataUS6 里的 job1
    private static final String TEST_JOB_TITLE = "Software Engineer";
    private static final String TEST_JOB_LOCATION = "Vancouver";
    private static final String TEST_JOB_TYPE = "Full-time";
    private static final String TEST_JOB_SALARY = "70";
    private static final String TEST_JOB_APPLICATION = "Apply on company website";

    @Rule
    public ActivityTestRule<JobDetailActivity> activityRule =
            new ActivityTestRule<>(JobDetailActivity.class, true, false);

    @Before
    public void setUp() {
        Intents.init();
        Intent intent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), JobDetailActivity.class);
/*
    public JobPost(String jobTitle, String jobDescription, String jobType, String salary, String jobLocation, String relevantInfo, String authorName, String authorEmail, String id, String instructions) {
        this.jobTitle = jobTitle;
        this.jobDescription = jobDescription;
        this.jobType = jobType;
        this.jobLocation = jobLocation;
        this.authorName = authorName;
        this.authorEmail = authorEmail;
        this.relevantInfo = relevantInfo;
        this.jobId = id;
        this.salary = salary;
        this.instructions = instructions;
    }
 */
        JobPost job = new JobPost(TEST_JOB_TITLE, "", TEST_JOB_TYPE, TEST_JOB_SALARY, TEST_JOB_LOCATION, "", "", "", TEST_JOB_ID, TEST_JOB_APPLICATION);
        intent.putExtra("job", job);
        activityRule.launchActivity(intent);
    }

    @After
    public void tearDown() {
        Intents.release();
    }
    @Test
    public void testJobDetailsDisplayed() {
        onView(withId(R.id.detailJobTitle)).check(matches(withText(TEST_JOB_TITLE)));
        onView(withId(R.id.detailJobLocation)).check(matches(withText(TEST_JOB_LOCATION)));
        onView(withId(R.id.detailJobType)).check(matches(withText(TEST_JOB_TYPE)));
        onView(withId(R.id.detailJobSalary)).check(matches(withText("Salary: " + TEST_JOB_SALARY)));
        onView(withId(R.id.detailJobApplication)).check(matches(withText(TEST_JOB_APPLICATION)));
    }
    @Test
    public void testApplyButtonNavigatesToJobApplication() {

        onView(withId(R.id.applyButton)).perform(click());
        Intents.intended(IntentMatchers.hasComponent(JobApplicationSubmission.class.getName()));

    }
}
