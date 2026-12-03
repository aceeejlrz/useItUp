package com.team15.useitup.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.team15.useitup.data.local.PantryDao;
import com.team15.useitup.data.local.ShoppingDao;
import com.team15.useitup.data.local.UseItUpDatabase;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class DaoTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 24);

    private UseItUpDatabase database;
    private PantryDao pantryDao;
    private ShoppingDao shoppingDao;

    @Before
    public void setUp() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        // Room blocks queries on the main thread; JUnit runs tests on the instrumentation thread.
        database = Room.inMemoryDatabaseBuilder(context, UseItUpDatabase.class).build();
        pantryDao = database.pantryDao();
        shoppingDao = database.shoppingDao();
    }

    @After
    public void tearDown() {
        database.close();
    }

    private static PantryItem pantry(long id, String name, int daysFromToday) {
        return new PantryItem(id, name, 1, "pcs", "Other", TODAY.plusDays(daysFromToday), TODAY);
    }

    private static List<String> pantryNames(List<PantryItem> items) {
        List<String> names = new ArrayList<>();
        for (PantryItem item : items) {
            names.add(item.getName());
        }
        return names;
    }

    private static List<String> shoppingNames(List<ShoppingItem> items) {
        List<String> names = new ArrayList<>();
        for (ShoppingItem item : items) {
            names.add(item.getName());
        }
        return names;
    }

    // ---- Pantry ----

    @Test
    public void pantry_startsEmpty() {
        assertTrue(pantryDao.getAll().isEmpty());
    }

    @Test
    public void pantry_insertedItemComesBackWithEveryField() {
        PantryItem milk = new PantryItem(7, "Milk", 1.5, "L", "Dairy",
                TODAY.plusDays(4), TODAY.minusDays(1));
        pantryDao.insertAll(Collections.singletonList(milk));

        List<PantryItem> all = pantryDao.getAll();

        assertEquals(1, all.size());
        assertEquals(milk, all.get(0));
    }

    @Test
    public void pantry_sortsByExpiryDateFirst() {
        pantryDao.insertAll(Arrays.asList(
                pantry(1, "Yogurt", 5),
                pantry(2, "Spinach", 1),
                pantry(3, "Old bread", -2),
                pantry(4, "Rice", 300)));

        assertEquals(Arrays.asList("Old bread", "Spinach", "Yogurt", "Rice"),
                pantryNames(pantryDao.getAll()));
    }

    @Test
    public void pantry_sameDateSortsByNameIgnoringCase() {
        pantryDao.insertAll(Arrays.asList(
                pantry(1, "carrots", 2),
                pantry(2, "Apples", 2),
                pantry(3, "bananas", 2)));

        assertEquals(Arrays.asList("Apples", "bananas", "carrots"),
                pantryNames(pantryDao.getAll()));
    }

    @Test
    public void pantry_sameDateAndNameSortsById() {
        pantryDao.insertAll(Arrays.asList(
                pantry(9, "Eggs", 3),
                pantry(2, "Eggs", 3)));

        List<PantryItem> all = pantryDao.getAll();

        assertEquals(2, all.get(0).getId());
        assertEquals(9, all.get(1).getId());
    }

    @Test
    public void pantry_replaceAllSwapsTheWholeList() {
        pantryDao.insertAll(Arrays.asList(pantry(1, "Old A", 1), pantry(2, "Old B", 2)));

        pantryDao.replaceAll(Collections.singletonList(pantry(3, "New", 1)));

        assertEquals(Collections.singletonList("New"), pantryNames(pantryDao.getAll()));
    }

    @Test
    public void pantry_replaceAllWithEmptyListClearsIt() {
        pantryDao.insertAll(Collections.singletonList(pantry(1, "Cheese", 1)));

        pantryDao.replaceAll(Collections.<PantryItem>emptyList());

        assertTrue(pantryDao.getAll().isEmpty());
    }

    // ---- Shopping list ----

    @Test
    public void shopping_keepsTheOrderItemsWereAdded() {
        shoppingDao.insertAll(Arrays.asList(
                new ShoppingItem(1, "Third", null, false, null, 3000L),
                new ShoppingItem(2, "First", "2 cans", false, null, 1000L),
                new ShoppingItem(3, "Second", null, true, "Curry", 2000L)));

        assertEquals(Arrays.asList("First", "Second", "Third"),
                shoppingNames(shoppingDao.getAll()));
    }

    @Test
    public void shopping_insertedItemComesBackWithEveryField() {
        ShoppingItem beans = new ShoppingItem(5, "Beans", "2 cans", true, "Chili", 1234L);
        shoppingDao.insertAll(Collections.singletonList(beans));

        ShoppingItem stored = shoppingDao.getAll().get(0);

        assertEquals(beans, stored);
        assertEquals("2 cans", stored.getQuantityNote());
        assertEquals("Chili", stored.getFromRecipe());
        assertEquals(1234L, stored.getCreatedAt());
    }

    @Test
    public void shopping_replaceAllSwapsTheWholeList() {
        shoppingDao.insertAll(Collections.singletonList(
                new ShoppingItem(1, "Old", null, false, null, 1L)));

        shoppingDao.replaceAll(Collections.singletonList(
                new ShoppingItem(2, "New", null, false, null, 2L)));

        assertEquals(Collections.singletonList("New"), shoppingNames(shoppingDao.getAll()));
    }
}