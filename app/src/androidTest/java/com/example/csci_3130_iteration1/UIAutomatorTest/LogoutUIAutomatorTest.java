package com.example.csci_3130_iteration1.UIAutomatorTest;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.Intents;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.ui.Account.Login;
import com.example.csci_3130_iteration1.ui.Employer.EmployerDashboard;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class LogoutUIAutomatorTest {
    private ActivityScenario<EmployerDashboard> scenario;
    private SharedPreferences sharedPreferences;

    @Before
    public void setup() {
        // Simulated login
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        sharedPreferences = context.getSharedPreferences("UserInfo", Context.MODE_PRIVATE);
        sharedPreferences.edit().putBoolean("isLoggedIn", true).apply();

        scenario = ActivityScenario.launch(EmployerDashboard.class);
    }

    @After
    public void tearDown() {
        // Close ActivityScenario
        if (scenario != null) {
            scenario.close();
        }
    }

    // Test 1：Can see Logout button
    @Test
    public void testLogoutOptionIsDisplayed() {
        onView(withId(R.id.LogoutButton)).check(matches(isDisplayed()));
    }

    // Test 2：Click Logout back to Login page
    @Test
    public void testLogoutRedirectsToLogin() {
        Intents.init();
        onView(withId(R.id.LogoutButton)).perform(click());
        intended(hasComponent(Login.class.getName()));
        Intents.release();
    }

    // Test 4：After logout clean all private data
    @Test
    public void testSessionDataClearedAfterLogout() {
        onView(withId(R.id.LogoutButton)).perform(click());
        assertTrue("Session data should be cleared after logout", sharedPreferences.getAll().isEmpty());
    }

    // Test 5：After logout notice re-login
    @Test
    public void testSecureFeatureAccessAfterLogout() {
        onView(withId(R.id.LogoutButton)).perform(click());
        ActivityScenario.launch(EmployerDashboard.class);
        pressBack();
        onView(withText("LoginWarning")).check(matches(isDisplayed()));
    }
}