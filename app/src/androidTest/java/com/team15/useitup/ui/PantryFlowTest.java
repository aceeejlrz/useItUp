package com.team15.useitup.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.swipeLeft;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;

import android.content.Context;
import android.view.View;

import androidx.preference.PreferenceManager;
import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.team15.useitup.R;
import com.team15.useitup.data.AppRepository;
import com.team15.useitup.data.PantryItem;
import com.team15.useitup.ui.main.MainActivity;
import com.team15.useitup.util.AppPrefs;

import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;


@RunWith(AndroidJUnit4.class)
public class PantryFlowTest {

    private final String name = "Espresso apples " + System.currentTimeMillis();
    private final String editedName = name + " edited";

    @Rule
    public final ActivityScenarioRule<MainActivity> activityRule;

    public PantryFlowTest() {
        // The prompt flag must be set before MainActivity starts, so this runs first.
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        PreferenceManager.getDefaultSharedPreferences(context).edit()
                .putBoolean(AppPrefs.KEY_NOTIFICATION_PROMPT_SHOWN, true)
                .commit();
        activityRule = new ActivityScenarioRule<>(MainActivity.class);
    }

    @Before
    public void startOnPantry() {
        onView(withId(R.id.fab)).check(matches(isDisplayed()));
    }

    @After
    public void removeTestItems() {
        AppRepository repository = AppRepository.get();
        for (PantryItem item : new ArrayList<>(repository.currentPantry())) {
            if (item.getName().startsWith(name)) {
                repository.deletePantryItem(item.getId());
            }
        }
    }

    private static Matcher<View> pantryList() {
        return allOf(withId(R.id.list), isDisplayed());
    }

    private static Matcher<View> onScreen(Matcher<View> matcher) {
        return allOf(matcher, isDisplayed());
    }

    @Test
    public void addEditDeleteAndUndo() {
        // Add
        onView(withId(R.id.fab)).perform(click());
        onView(withId(R.id.name)).perform(replaceText(name));
        onView(withId(R.id.quantity)).perform(replaceText("2"));
        closeSoftKeyboard();
        onView(withId(R.id.expiry)).perform(scrollTo(), click());
        // The date picker opens on today; confirm it.
        onView(withId(com.google.android.material.R.id.confirm_button)).perform(click());
        onView(withId(R.id.save)).perform(scrollTo(), click());

        // The new item is in the pantry list
        Eventually.check(() -> onView(pantryList())
                .perform(RecyclerViewActions.scrollTo(hasDescendant(withText(name)))));
        onView(onScreen(withText(name))).check(matches(isDisplayed()));

        // Edit its name
        onView(pantryList()).perform(
                RecyclerViewActions.actionOnItem(hasDescendant(withText(name)), click()));
        onView(withId(R.id.name)).perform(replaceText(editedName));
        closeSoftKeyboard();
        onView(withId(R.id.save)).perform(scrollTo(), click());

        Eventually.check(() -> onView(pantryList())
                .perform(RecyclerViewActions.scrollTo(hasDescendant(withText(editedName)))));
        onView(onScreen(withText(editedName))).check(matches(isDisplayed()));
        // The list briefly shows the old and new row together while it updates.
        Eventually.check(() -> onView(onScreen(withText(name))).check(doesNotExist()));

        // Swipe to delete
        onView(pantryList()).perform(
                RecyclerViewActions.actionOnItem(hasDescendant(withText(editedName)), swipeLeft()));
        // The snackbar slides up from the bottom, so give it a moment to be fully on screen.
        Eventually.check(() -> onView(onScreen(withText(R.string.item_deleted)))
                .check(matches(isDisplayed())));
        Eventually.check(() -> onView(onScreen(withText(editedName))).check(doesNotExist()));

        // Undo brings it back
        Eventually.check(() -> onView(onScreen(withText(R.string.undo))).perform(click()));
        Eventually.check(() -> onView(pantryList())
                .perform(RecyclerViewActions.scrollTo(hasDescendant(withText(editedName)))));
        onView(onScreen(withText(editedName))).check(matches(isDisplayed()));
    }

    @Test
    public void saveWithoutAnythingShowsErrorsAndStaysOnTheForm() {
        onView(withId(R.id.fab)).perform(click());
        onView(withId(R.id.save)).perform(scrollTo(), click());

        onView(onScreen(withText(R.string.error_name_required))).check(matches(isDisplayed()));
        onView(withId(R.id.save)).check(matches(isDisplayed()));
    }
}