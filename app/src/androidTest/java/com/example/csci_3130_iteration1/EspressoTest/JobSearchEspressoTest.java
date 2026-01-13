package com.example.csci_3130_iteration1.EspressoTest;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.init;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.Intents.release;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasAction;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.models.VirtualJobDataUS6;
import com.example.csci_3130_iteration1.util.RecyclerViewChildActions;
import com.example.csci_3130_iteration1.ui.Employee.JobDetailActivity;
import com.example.csci_3130_iteration1.ui.Employee.JobSearchActivity;
import com.example.csci_3130_iteration1.util.ScrollToPositionAction;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class JobSearchEspressoTest {

    private ActivityScenario<JobSearchActivity> scenario;

    @Before
    public void setup() throws InterruptedException {
        VirtualJobDataUS6.seedData();
        scenario = ActivityScenario.launch(JobSearchActivity.class);
        Thread.sleep(1000);
        onView(withId(R.id.etLocation)).perform(typeText("Dalhousie University"), closeSoftKeyboard());
        onView(withId(R.id.etMinSalary)).perform(typeText("60"), closeSoftKeyboard());
        onView(withId(R.id.spinnerJobType)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Full-time"))).perform(click());
        onView(withId(R.id.btnSearch)).perform(click());
        Thread.sleep(3000);
    }

    @Test
    public void testSearchMultipleItems() {
        onView(withText("Software Engineer")).check(matches(isDisplayed()));
        onView(withId(R.id.recyclerViewJobs)).perform(new ScrollToPositionAction(1));
        onView(withText("Senior Developer")).check(matches(isDisplayed()));
    }

    @Test
    public void testClickSeniorDeveloperNavigatesToDetail() {
        init();
        onView(withId(R.id.recyclerViewJobs)).perform(new ScrollToPositionAction(1));
        onView(withText("Senior Developer")).perform(click());
        intended(hasComponent(JobDetailActivity.class.getName()));
        release();
    }
    @Test
    public void testTopMapIconClick_OpensMap() {
        init();
        onView(withId(R.id.etLocation)).perform(click());
        onView(withId(R.id.ivTopMapIcon)).perform(click());
        intended(hasAction(containsString("android.intent.action.VIEW")));
        release();
    }

    @Test
    public void testMapIconClickForSoftwareEngineer() {
        init();
        onView(withId(R.id.recyclerViewJobs)).perform(RecyclerViewChildActions.clickChildViewWithTitleAndId("Software Engineer", R.id.ivMapIcon));
        intended(hasAction(containsString("android.intent.action.VIEW")));
        release();
    }

    @After
    public void tearDown() {
        if (scenario != null) {
            scenario.close();
        }
    }
}
