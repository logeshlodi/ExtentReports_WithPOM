package listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import config.Config;
import logs.Log;

/**
 * Re-runs a failed test up to {@code retry.max} times (default 1, set in config.properties).
 *
 * <p>TestNG makes one Retry object per test method, so the counter is per test.
 * Retries hide flaky tests rather than fix them: keep the count low and look at every
 * test that needed one. The screenshot is taken by TestListener, not here, so a failure is
 * captured once.
 */
public class Retry implements IRetryAnalyzer {

    private final int maxRetries = Config.getInt("retry.max", 1);
    private int attempts;

    @Override
    public boolean retry(ITestResult result) {
        if (attempts < maxRetries) {
            attempts++;
            Log.warn("Retrying " + result.getName() + " (retry " + attempts + " of " + maxRetries + ")");
            return true;
        }
        return false;
    }
}
