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
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiScrollable;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.example.csci_3130_iteration1.models.VirtualJobDataUS6;
import com.example.csci_3130_iteration1.ui.Employee.JobSearchActivity;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class JobSearchUIAutomatorTest {

    private static final int LAUNCH_TIMEOUT = 10000;
    private UiDevice device;
    private String packageName;

    @Before
    public void setup() throws UiObjectNotFoundException {
        VirtualJobDataUS6.seedData();
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = new Intent(context, JobSearchActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
        packageName = context.getPackageName();
        device.wait(Until.hasObject(By.pkg(packageName).depth(0)), LAUNCH_TIMEOUT);
        UiObject locationField = device.findObject(new UiSelector().resourceId(packageName + ":id/etLocation"));
        locationField.setText("Dalhousie University");
        UiObject minSalaryField = device.findObject(new UiSelector().resourceId(packageName + ":id/etMinSalary"));
        minSalaryField.setText("60");
        UiObject spinner = device.findObject(new UiSelector().resourceId(packageName + ":id/spinnerJobType"));
        spinner.click();
        device.wait(Until.hasObject(By.text("Full-time")), LAUNCH_TIMEOUT);
        UiObject fullTimeOption = device.findObject(new UiSelector().text("Full-time"));
        fullTimeOption.click();
        UiObject searchButton = device.findObject(new UiSelector().resourceId(packageName + ":id/btnSearch"));
        searchButton.click();
        device.wait(Until.hasObject(By.text("Software Engineer")), LAUNCH_TIMEOUT);

    }
    //US6
    @Test
    public void testClickSeniorDeveloperNavigatesToDetail() throws UiObjectNotFoundException {
        UiScrollable jobList = new UiScrollable(
                new UiSelector().className("androidx.recyclerview.widget.RecyclerView")
        );
        jobList.scrollTextIntoView("Senior Developer");
        device.wait(Until.hasObject(By.text("Senior Developer")), LAUNCH_TIMEOUT);

        UiObject seniorDeveloper = device.findObject(new UiSelector().text("Senior Developer"));
        assertTrue("'Senior Developer' should be displayed", seniorDeveloper.exists());
        seniorDeveloper.clickAndWaitForNewWindow();
        UiObject detailTitle = device.findObject(new UiSelector().resourceId(packageName + ":id/detailJobTitle"));
        assertTrue("Detail title should be displayed", detailTitle.exists());
    }

    @Test
    public void testMapIconClickForSoftwareEngineer() throws UiObjectNotFoundException {
        UiObject mapIcon = device.findObject(new UiSelector().resourceId(packageName + ":id/ivMapIcon").instance(0));
        assertTrue("Map icon for 'Software Engineer' should be displayed", mapIcon.exists());
        mapIcon.clickAndWaitForNewWindow();
        String currentPackage = device.getCurrentPackageName();
        assertTrue("Google Maps should be launched", currentPackage.equals("com.google.android.apps.maps"));
    }

        @Test
    public void testTopMapIcon_OpensMap() throws UiObjectNotFoundException {
        UiObject locationField = device.findObject(new UiSelector().resourceId(packageName + ":id/etLocation"));
        locationField.setText("Dalhousie University");
        UiObject topMapIcon = device.findObject(new UiSelector().resourceId(packageName + ":id/ivTopMapIcon"));
        assertTrue("Top map icon should be displayed", topMapIcon.exists());
        topMapIcon.clickAndWaitForNewWindow();
        String currentPackage = device.getCurrentPackageName();
        assertTrue("Google Maps should be launched", currentPackage.equals("com.google.android.apps.maps"));
    }

    //US7 Job_Application_Details
    @Test
    public void testApplyButtonNavigatesToJobApplication() throws UiObjectNotFoundException {

        UiObject locationField = device.findObject(
                new UiSelector().resourceId(packageName + ":id/etLocation"));
        locationField.setText("Vancouver");
        UiObject searchButton = device.findObject(
                new UiSelector().resourceId(packageName + ":id/btnSearch"));
        searchButton.click();
        device.wait(Until.hasObject(By.text("Senior Developer")), LAUNCH_TIMEOUT);

        UiScrollable jobList = new UiScrollable(
                new UiSelector().className("androidx.recyclerview.widget.RecyclerView"));
        jobList.scrollTextIntoView("Senior Developer");
        UiObject seniorDeveloper = device.findObject(new UiSelector().text("Senior Developer"));
        assertTrue("'Senior Developer' item should be displayed", seniorDeveloper.exists());
        seniorDeveloper.clickAndWaitForNewWindow();
        UiObject applyButton = device.findObject(
                new UiSelector().resourceId(packageName + ":id/applyButton"));
        assertTrue("Apply button should be displayed in Detail page", applyButton.exists());
    }
}

