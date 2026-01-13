package com.example.csci_3130_iteration1.EspressoTest;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.ui.Account.Login;
import com.example.csci_3130_iteration1.ui.Employee.EmployeePreferredEmployersActivity;
import com.example.csci_3130_iteration1.ui.Employee.EmployerProfileActivity;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;

@RunWith(AndroidJUnit4.class)
public class EmployeePreferredEmployersEspressoTest {

    @Before
    public void loginFirst() throws InterruptedException {
        ActivityScenario.launch(Login.class);
        onView(withId(R.id.emailBox)).perform(typeText("20210327www@gmail.com"), closeSoftKeyboard());
        onView(withId(R.id.passwordBox)).perform(typeText("Wjy11111111"), closeSoftKeyboard());
        onView(withId(R.id.roleSpinner)).perform(click());
        onView(withText("Employee")).perform(click());
        onView(withId(R.id.LoginButton)).perform(click());
        Thread.sleep(3000);
    }

    @Test
    public void testAddPreferredEmployerAndVerify() throws InterruptedException {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), EmployerProfileActivity.class);
        intent.putExtra("employerName", "Test Employer");
        intent.putExtra("employerEmail", "test@employer.com");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ActivityScenario.launch(intent);
        onView(withId(R.id.btnAddToPreferred)).perform(click());
        Thread.sleep(2000);
        ActivityScenario.launch(EmployeePreferredEmployersActivity.class);
        Thread.sleep(2000);
        onView(withText("test@employer.com")).check(matches(isDisplayed()));
    }
}
