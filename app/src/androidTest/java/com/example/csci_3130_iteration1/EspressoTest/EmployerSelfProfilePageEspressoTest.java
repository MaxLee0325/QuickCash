package com.example.csci_3130_iteration1.EspressoTest;

import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.ui.Employer.EmployerSelfProfile;

import org.junit.Rule;
import org.junit.Test;

public class EmployerSelfProfilePageEspressoTest {

    @Rule
    public ActivityScenarioRule<EmployerSelfProfile> activityRule =
            new ActivityScenarioRule<>(EmployerSelfProfile.class);

    @Test
    public void testFormFieldsVisible() {
        Espresso.onView(withId(R.id.rating)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.rating_title)).check(matches(isDisplayed()));
        Espresso.onView(withId(R.id.profile_page_title)).check(matches(isDisplayed()));
    }
}
