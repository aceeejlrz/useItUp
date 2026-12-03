package com.team15.useitup;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.team15.useitup.data.PantryItem;
import com.team15.useitup.util.NotificationHelper;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Which pantry items the daily reminder lists (FR-03). */
public class ExpiringSoonTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 24);

    private static PantryItem item(long id, String name, int daysFromToday) {
        return new PantryItem(id, name, 1, "pcs", "Other",
                TODAY.plusDays(daysFromToday), TODAY.minusDays(7));
    }

    private static List<String> names(List<PantryItem> items) {
        List<String> names = new ArrayList<>();
        for (PantryItem item : items) {
            names.add(item.getName());
        }
        return names;
    }

    @Test
    public void includesTodayUpToTheLastDayOfTheWindow() {
        List<PantryItem> pantry = Arrays.asList(
                item(1, "today", 0),
                item(2, "tomorrow", 1),
                item(3, "last day", 3),
                item(4, "one day too late", 4));

        List<PantryItem> soon = NotificationHelper.expiringSoon(pantry, 3, TODAY);

        assertEquals(Arrays.asList("today", "tomorrow", "last day"), names(soon));
    }

    @Test
    public void leavesOutItemsThatAlreadyExpired() {
        List<PantryItem> pantry = Arrays.asList(
                item(1, "yesterday", -1),
                item(2, "last week", -7),
                item(3, "in two days", 2));

        List<PantryItem> soon = NotificationHelper.expiringSoon(pantry, 3, TODAY);

        assertEquals(Collections.singletonList("in two days"), names(soon));
    }

    @Test
    public void followsTheAlertWindowSetting() {
        List<PantryItem> pantry = Arrays.asList(
                item(1, "in 1 day", 1),
                item(2, "in 5 days", 5),
                item(3, "in 7 days", 7));

        assertEquals(Collections.singletonList("in 1 day"),
                names(NotificationHelper.expiringSoon(pantry, 1, TODAY)));
        assertEquals(Arrays.asList("in 1 day", "in 5 days", "in 7 days"),
                names(NotificationHelper.expiringSoon(pantry, 7, TODAY)));
    }

    @Test
    public void keepsThePantryOrder() {
        List<PantryItem> pantry = Arrays.asList(
                item(1, "milk", 2),
                item(2, "bread", 0),
                item(3, "eggs", 1));

        assertEquals(Arrays.asList("milk", "bread", "eggs"),
                names(NotificationHelper.expiringSoon(pantry, 3, TODAY)));
    }

    @Test
    public void emptyPantryMeansNoReminder() {
        assertTrue(NotificationHelper.expiringSoon(
                Collections.<PantryItem>emptyList(), 3, TODAY).isEmpty());
    }
}