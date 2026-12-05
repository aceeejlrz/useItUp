package com.team15.useitup.ui;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.content.Context;
import android.os.Build;

import androidx.annotation.Nullable;
import androidx.preference.PreferenceManager;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.team15.useitup.R;
import com.team15.useitup.ui.settings.SettingsActivity;
import com.team15.useitup.util.AppPrefs;
import com.team15.useitup.worker.ReminderScheduler;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;
import java.util.UUID;

@RunWith(AndroidJUnit4.class)
public class SettingsReminderTest {

    private Context context;
    private WorkManager workManager;

    @Before
    public void setUp() throws Exception {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        workManager = WorkManager.getInstance(context);

        // Grant the permission up front so turning reminders on does not open the system popup.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            InstrumentationRegistry.getInstrumentation().getUiAutomation()
                    .grantRuntimePermission(context.getPackageName(),
                            Manifest.permission.POST_NOTIFICATIONS);
        }

        // Start from reminders on with a scheduled job.
        PreferenceManager.getDefaultSharedPreferences(context).edit()
                .putBoolean(AppPrefs.KEY_REMINDERS, true)
                .commit();
        ReminderScheduler.schedule(context, true);
        Eventually.checkThrowing(() -> assertNotNull(enqueuedJob()));
    }

    @After
    public void restoreReminders() {
        PreferenceManager.getDefaultSharedPreferences(context).edit()
                .putBoolean(AppPrefs.KEY_REMINDERS, true)
                .commit();
        ReminderScheduler.schedule(context, true);
    }

    //The scheduled (not finished) daily job, or null if there is none.
    @Nullable
    private WorkInfo enqueuedJob() throws Exception {
        List<WorkInfo> infos = workManager
                .getWorkInfosForUniqueWork(ReminderScheduler.WORK_NAME).get();
        for (WorkInfo info : infos) {
            if (info.getState() == WorkInfo.State.ENQUEUED) {
                return info;
            }
        }
        return null;
    }

    @Test
    public void turningRemindersOffCancelsTheJob() {
        try (ActivityScenario<SettingsActivity> ignored =
                     ActivityScenario.launch(SettingsActivity.intent(context))) {
            onView(withText(R.string.pref_daily_title)).perform(click());

            assertFalse(AppPrefs.remindersEnabled(context));
            Eventually.checkThrowing(() -> assertNull(enqueuedJob()));
        }
    }

    @Test
    public void turningRemindersBackOnSchedulesANewJob() throws Exception {
        UUID original = enqueuedJob().getId();

        try (ActivityScenario<SettingsActivity> ignored =
                     ActivityScenario.launch(SettingsActivity.intent(context))) {
            onView(withText(R.string.pref_daily_title)).perform(click()); // off
            Eventually.checkThrowing(() -> assertNull(enqueuedJob()));

            onView(withText(R.string.pref_daily_title)).perform(click()); // back on

            assertTrue(AppPrefs.remindersEnabled(context));
            Eventually.checkThrowing(() -> {
                WorkInfo job = enqueuedJob();
                assertNotNull(job);
                assertNotEquals(original, job.getId());
            });
        }
    }

    @Test
    public void openingTheAppAgainKeepsTheExistingJob() throws Exception {
        UUID original = enqueuedJob().getId();

        // UseItUpApp calls this on every launch; KEEP must not replace the job.
        ReminderScheduler.schedule(context, false);

        Eventually.checkThrowing(() -> assertEquals(original, enqueuedJob().getId()));
    }
}