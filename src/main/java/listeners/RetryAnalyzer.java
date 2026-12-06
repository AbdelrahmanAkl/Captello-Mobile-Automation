package listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import utilities.ConfigUtils;
import utilities.logsUtils;

public class RetryAnalyzer implements IRetryAnalyzer {

    private int attempt = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (attempt < ConfigUtils.getRetryCount()) {
            attempt++;
            logsUtils.warn("Retrying " + result.getName() + " (attempt " + (attempt + 1) + ")");
            return true;
        }
        return false;
    }
}
