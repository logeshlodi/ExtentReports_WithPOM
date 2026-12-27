package io.github.logeshlodi.extentreports.reports;

import com.aventstack.extentreports.ExtentTest;

/**
 * Keeps the ExtentTest of the test running on the current thread.
 *
 * <p>Why a ThreadLocal instead of the old {@code Map<threadId, ExtentTest>}: a plain HashMap is
 * not thread safe, {@code Thread.getId()} is deprecated, and thread ids are reused by pools.
 * A ThreadLocal gives each thread its own slot with no locking.
 */
public final class ExtentTestManager {

    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();

    private ExtentTestManager() {
    }

    /** The current thread's report entry, or null outside a test. */
    public static ExtentTest getTest() {
        return CURRENT.get();
    }

    /** Creates a report entry for a test and makes it the current one for this thread. */
    public static ExtentTest startTest(String testName, String description) {
        ExtentTest test = ExtentManager.getExtentReports().createTest(testName, description);
        CURRENT.set(test);
        return test;
    }

    public static void endTest() {
        CURRENT.remove();
    }
}
