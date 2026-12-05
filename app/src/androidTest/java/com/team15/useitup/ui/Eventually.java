package com.team15.useitup.ui;

import android.os.SystemClock;

final class Eventually {

    private static final long TIMEOUT_MS = 5_000;
    private static final long STEP_MS = 100;

    private Eventually() {
    }

    static void check(Runnable assertion) {
        long deadline = SystemClock.uptimeMillis() + TIMEOUT_MS;
        while (true) {
            try {
                assertion.run();
                return;
            } catch (Throwable failure) {
                if (SystemClock.uptimeMillis() > deadline) {
                    throw failure;
                }
                SystemClock.sleep(STEP_MS);
            }
        }
    }

    interface ThrowingCheck {
        void run() throws Exception;
    }

    static void checkThrowing(ThrowingCheck assertion) {
        check(() -> {
            try {
                assertion.run();
            } catch (Exception e) {
                throw new AssertionError(e);
            }
        });
    }
}