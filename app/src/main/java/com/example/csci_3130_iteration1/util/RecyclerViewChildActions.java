package com.example.csci_3130_iteration1.util;

import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.espresso.PerformException;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import com.example.csci_3130_iteration1.R;


import org.hamcrest.Matcher;

import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static org.hamcrest.Matchers.allOf;

// For US-6 Test part
public class RecyclerViewChildActions {
    public static ViewAction clickChildViewWithTitleAndId(final String title, final int childId) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return allOf(isAssignableFrom(RecyclerView.class), isDisplayed());
            }

            @Override
            public String getDescription() {
                return "Click child with id " + childId + " in item with title \"" + title + "\"";
            }

            @Override
            public void perform(UiController uiController, View view) {
                RecyclerView recyclerView = (RecyclerView) view;
                for (int i = 0; i < recyclerView.getChildCount(); i++) {
                    View itemView = recyclerView.getChildAt(i);
                    TextView titleView = itemView.findViewById(R.id.jobTitle);
                    if (titleView != null && title.equals(titleView.getText().toString())) {
                        View iconView = itemView.findViewById(childId);
                        if (iconView != null) {
                            iconView.performClick();
                            uiController.loopMainThreadUntilIdle();
                            return;
                        }
                    }
                }
                throw new PerformException.Builder()
                        .withActionDescription(getDescription())
                        .withViewDescription("No item with title \"" + title + "\" or childId " + childId + " not found.")
                        .build();
            }
        };
    }
}
