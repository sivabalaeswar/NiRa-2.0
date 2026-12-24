package com.nira.app;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.rule.ActivityTestRule;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withHint;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

@RunWith(AndroidJUnit4.class)
public final class MainActivitySmokeTest {
    @Rule
    public ActivityTestRule<MainActivity> activityRule =
            new ActivityTestRule<>(MainActivity.class);

    @Test
    public void homeScreenAndComposerAreVisibleAfterLaunch() {
        onView(withText("NiRa ♡")).check(matches(isDisplayed()));
        onView(withText("Vanakkam! ♡")).check(matches(isDisplayed()));
        onView(withText("Traditional")).check(matches(isDisplayed()));
        onView(withText("Casual")).check(matches(isDisplayed()));
        onView(withText("Modern")).check(matches(isDisplayed()));
        onView(withText("Intimacy")).check(matches(isDisplayed()));
        onView(withHint("Message NiRa...")).check(matches(isDisplayed()));
        onView(withText("➤")).check(matches(isDisplayed()));
    }

    @Test
    public void sidebarOpensAndShowsMainSections() {
        onView(withText("☰")).perform(click());
        onView(withText("Ask")).check(matches(isDisplayed()));
        onView(withText("Tools")).check(matches(isDisplayed()));
        onView(withText("Memory")).check(matches(isDisplayed()));
        onView(withText("Modules")).check(matches(isDisplayed()));
        onView(withText("Settings")).check(matches(isDisplayed()));
    }
}
