package com.example.csci_3130_iteration1.EspressoTest;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.ui.Account.Login;
import com.example.csci_3130_iteration1.ui.Account.ResetPassword;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ResetPasswordEspressoTest {

    @Before
    public void setUp() {
        Intents.init(); // Initialize Intents before each test
    }

    @After
    public void tearDown() {
        Intents.release(); // Always release Intents after each test
    }

    @Test
    public void testErrorForUnregisteredEmail() throws InterruptedException {
        ActivityScenario.launch(ResetPassword.class);
        onView(withId(R.id.emailBox)).perform(typeText("jn789234@dal.ca"));
        onView(withId(R.id.sendResetLinkButton)).perform(click());
        Thread.sleep(3000);
        onView(withId(R.id.statusLabel)).check(matches(withText("This email is not registered.")));
    }

    @Test
    public void testBackToLoginNavigation() {
        ActivityScenario.launch(ResetPassword.class);
        onView(withId(R.id.backToLoginButton)).perform(click());
        intended(hasComponent(Login.class.getName()));
    }
}