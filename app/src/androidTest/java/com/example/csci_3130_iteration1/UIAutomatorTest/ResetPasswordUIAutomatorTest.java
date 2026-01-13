package com.example.csci_3130_iteration1.UIAutomatorTest;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.csci_3130_iteration1.ui.Account.ResetPassword;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ResetPasswordUIAutomatorTest {

    private static final int LAUNCH_TIMEOUT = 5000;
    private UiDevice device;
    private String packageName = "com.example.csci_3130_iteration1";

    @Before
    public void setup() {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = new Intent(context, ResetPassword.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
        device.wait(Until.hasObject(By.res(packageName, "emailBox")), LAUNCH_TIMEOUT);
    }

    @Test
    public void testRequiredFieldsDisplayed(){
        UiObject userNameBox = device.findObject(new UiSelector().text("Send Reset Link"));
        assertTrue(userNameBox.exists());
        UiObject phoneNumberBox = device.findObject(new UiSelector().text("Back to Login"));
        assertTrue(phoneNumberBox.exists());
        UiObject emailBox = device.findObject(new UiSelector().text("Enter your registered email"));
        assertTrue(emailBox.exists());
    }

    @Test
    public void testResetEmailForUnregisteredEmail() throws Exception {
        UiObject emailBox = device.findObject(new UiSelector().resourceId(packageName + ":id/emailBox"));
        emailBox.setText("not_registered@dal.ca");
        UiObject sendButton = device.findObject(new UiSelector().resourceId(packageName + ":id/sendResetLinkButton"));
        sendButton.click();
        device.wait(Until.hasObject(By.text("This email is not registered.")), LAUNCH_TIMEOUT);
        UiObject statusLabel = device.findObject(new UiSelector().resourceId(packageName + ":id/statusLabel"));
        String statusText = statusLabel.getText();
        assertTrue("Expected 'This email is not registered.' message, but got: " + statusText,
                statusText.equals("This email is not registered."));
    }

    @Test
    public void testBackToLoginNavigation() throws Exception {
        UiObject backToLogin = device.findObject(new UiSelector().resourceId(packageName + ":id/backToLoginButton"));
        backToLogin.click();
        device.wait(Until.hasObject(By.res(packageName, "emailBox")), LAUNCH_TIMEOUT);
        UiObject loginEmailBox = device.findObject(new UiSelector().resourceId(packageName + ":id/emailBox"));
        assertTrue("Login screen should display email box", loginEmailBox.exists());
    }
}