package com.example.csci_3130_iteration1.util;

import android.view.View;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;

import org.hamcrest.Matcher;

import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static org.hamcrest.Matchers.allOf;

// For US-6 Test part
public class ScrollToPositionAction implements ViewAction {
    private final int position;

    public ScrollToPositionAction(int position) {
        this.position = position;
    }

    @Override
    public Matcher<View> getConstraints() {
        return allOf(isAssignableFrom(RecyclerView.class), isDisplayed());
    }

    @Override
    public String getDescription() {
        return "Scroll RecyclerView to position: " + position;
    }

    @Override
    public void perform(UiController uiController, View view) {
        RecyclerView recyclerView = (RecyclerView) view;
        recyclerView.scrollToPosition(position);
        uiController.loopMainThreadUntilIdle();
    }
}