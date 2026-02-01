package com.rk202899.aivirtualdoctor;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.action.ViewActions;

import com.rk202899.aivirtualdoctor.ui.activities.MainActivity;
import com.rk202899.aivirtualdoctor.R;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

@RunWith(AndroidJUnit4.class)
public class UiFlowIntegrationTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void testLoginScreenDisplay() {
        // Verify Login Screen elements are visible
        onView(withId(R.id.tvAppTitle)).check(matches(isDisplayed()));
        onView(withId(R.id.btnLogin)).check(matches(isDisplayed()));
    }

    @Test
    public void testLoginInputInteraction() {
        // Type email
        onView(withId(R.id.etEmail))
            .perform(ViewActions.typeText("test@example.com"), ViewActions.closeSoftKeyboard());

        // Type password
        onView(withId(R.id.etPassword))
            .perform(ViewActions.typeText("password123"), ViewActions.closeSoftKeyboard());

        // Click Login
        onView(withId(R.id.btnLogin)).perform(ViewActions.click());
        
        // Note: Without real backend response mocking, we can't easily assert success/fail 
        // effectively without identifying the error Toast or Snackbar.
        // But verifying we CAN click ensures the graph is wired.
    }
}
