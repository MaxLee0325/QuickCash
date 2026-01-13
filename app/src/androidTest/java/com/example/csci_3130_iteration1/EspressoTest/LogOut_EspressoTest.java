package com.example.csci_3130_iteration1.EspressoTest;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;


import static androidx.test.espresso.assertion.ViewAssertions.matches;

import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.junit.Assert.assertTrue;

import androidx.test.espresso.intent.Intents;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.ui.Employer.EmployerDashboard;
import com.example.csci_3130_iteration1.ui.Account.Login;

import org.junit.Before;
import org.junit.Test;

public class LogOut_EspressoTest {
    public ActivityScenario<EmployerDashboard> scenario;

    private SharedPreferences sharedPreferences;

    @Before
    public void setup() {
        Context context= InstrumentationRegistry.getInstrumentation().getTargetContext();
        sharedPreferences = context.getSharedPreferences("UserInfo", Context.MODE_PRIVATE);

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("isLoggedIn", true);
        editor.apply();

        scenario = ActivityScenario.launch(EmployerDashboard.class);
    }

    @Test
    public void testLogoutButtonDisplayed() {
        onView(ViewMatchers.withId(R.id.LogoutButton)).check(matches(isDisplayed()));
    }

    @Test
    public void testLogoutToLogin() {
        Intents.init();
        onView(withId(R.id.LogoutButton)).perform(click());
        intended(hasComponent(Login.class.getName()));
        assertTrue("SharedPreferences is not empty after logout",sharedPreferences.getAll().isEmpty());
    }

    @Test
    public void testAccessRestrictedLogout() {
        onView(withId(R.id.LogoutButton)).perform(click());
        ActivityScenario.launch(EmployerDashboard.class);
        pressBack();
        onView(withText("LoginWarning")).check(matches(isDisplayed()));
    }

    @Test
    public void testClearAfterLogout(){
        onView(withId(R.id.LogoutButton)).perform(click());
        assertTrue("SharedPreferences is not empty after logout",sharedPreferences.getAll().isEmpty());
    }

}
