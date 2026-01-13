package com.example.csci_3130_iteration1.UIAutomatorTest;

import android.content.Context;
import android.content.Intent;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.*;

import com.example.csci_3130_iteration1.ui.Employee.EmployeePreferredEmployersActivity;
import com.example.csci_3130_iteration1.ui.Employee.EmployerProfileActivity;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class EmployeePreferredUIAutomatorTest {

    private static final String PACKAGE_NAME = "com.example.csci_3130_iteration1";
    private static final long TIMEOUT = 5000;
    private UiDevice mDevice;

    @Before
    public void setUp() throws Exception {
        mDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_NAME);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
        mDevice.wait(Until.hasObject(By.text("Email")), TIMEOUT);
        mDevice.findObject(new UiSelector().text("Email")).setText("20210327www@gmail.com");
        mDevice.findObject(new UiSelector().text("Password")).setText("Wjy11111111");
        mDevice.findObject(new UiSelector().text("Select your role")).click();
        mDevice.findObject(new UiSelector().text("Employee")).click();
        mDevice.findObject(new UiSelector().text("Login")).click();
        mDevice.wait(Until.hasObject(By.text("Search Jobs")), TIMEOUT);
    }

    @Test
    public void testAddEmployerAndVerifyInPreferredList() throws Exception {
        Context context = ApplicationProvider.getApplicationContext();
        Intent profileIntent = new Intent(context, EmployerProfileActivity.class);
        profileIntent.putExtra("employerName", "Test Employer");
        profileIntent.putExtra("employerEmail", "test@employer.com");
        profileIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(profileIntent);
        mDevice.wait(Until.hasObject(By.res(PACKAGE_NAME, "btnAddToPreferred")), TIMEOUT);
        mDevice.findObject(By.res(PACKAGE_NAME, "btnAddToPreferred")).click();
        Thread.sleep(2000);
        Intent preferredIntent = new Intent(context, EmployeePreferredEmployersActivity.class);
        preferredIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(preferredIntent);
        mDevice.wait(Until.hasObject(By.res(PACKAGE_NAME, "rvPreferredEmployers")), TIMEOUT);
        List<UiObject2> preferredList = mDevice.findObjects(By.text("test@employer.com"));
        assertTrue("Preferred employer 'test@employer.com' not found", !preferredList.isEmpty());
    }
}

