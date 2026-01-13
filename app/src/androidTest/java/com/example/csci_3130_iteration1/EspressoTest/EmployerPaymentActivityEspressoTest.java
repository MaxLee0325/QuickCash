package com.example.csci_3130_iteration1.EspressoTest;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.intent.Intents;
import androidx.test.espresso.intent.matcher.IntentMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.models.JobOffer;
import com.example.csci_3130_iteration1.ui.Employer.EmployerPaymentActivity;
import com.paypal.android.sdk.payments.PaymentActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

@RunWith(AndroidJUnit4.class)
public class EmployerPaymentActivityEspressoTest {

    private JobOffer testJobOffer;

    @Before
    public void setUp() {
        testJobOffer = new JobOffer();
        testJobOffer.setJobOfferId("test-job-123");
        testJobOffer.setStatus("pending");

        Intents.init();
    }

    @After
    public void tearDown() {
        Intents.release();
    }

    private Intent createTestIntent() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), EmployerPaymentActivity.class);
        intent.putExtra("jobOffer", testJobOffer);
        return intent;
    }

    @Test
    public void testUIElementsDisplayed() {
        try (ActivityScenario<EmployerPaymentActivity> scenario = ActivityScenario.launch(createTestIntent())) {
            onView(withId(R.id.enterAmtET)).check(matches(isDisplayed()));
            onView(withId(R.id.payNowBtn)).check(matches(isDisplayed()));
            onView(withId(R.id.paymentStatusTV)).check(matches(isDisplayed()));
            onView(withId(R.id.btnBack)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void testPaymentStatusInitialText() {
        try (ActivityScenario<EmployerPaymentActivity> scenario = ActivityScenario.launch(createTestIntent())) {
            onView(withId(R.id.paymentStatusTV)).check(matches(withText("Payment Status")));
        }
    }

    @Test
    public void testEnterAmountAndClickPay() {
        try (ActivityScenario<EmployerPaymentActivity> scenario = ActivityScenario.launch(createTestIntent())) {

            onView(withId(R.id.enterAmtET)).perform(typeText("50.00"), closeSoftKeyboard());

            onView(withId(R.id.payNowBtn)).perform(click());

            intended(IntentMatchers.hasComponent(PaymentActivity.class.getName()));
        }
    }

    @Test
    public void testClickBackButton() {
        try (ActivityScenario<EmployerPaymentActivity> scenario = ActivityScenario.launch(createTestIntent())) {
            onView(withId(R.id.btnBack)).perform(click());
        }
    }
}