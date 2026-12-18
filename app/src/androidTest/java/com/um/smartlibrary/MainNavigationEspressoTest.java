package com.um.smartlibrary;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

/**
 * Espresso UI test skeleton for navigating between Auth screens.
 */
@RunWith(AndroidJUnit4.class)
public class MainNavigationEspressoTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void navigateFromLoginToRegister_displaysCreateAccountButton() {
        onView(withId(R.id.tv_go_register)).perform(click());
        onView(withId(R.id.btn_register)).check(matches(isDisplayed()));
    }

    @Test
    public void navigateFromLoginToForgotPassword_displaysSendResetButton() {
        onView(withId(R.id.tv_forgot_password)).perform(click());
        onView(withId(R.id.btn_send_reset)).check(matches(isDisplayed()));
    }
}
