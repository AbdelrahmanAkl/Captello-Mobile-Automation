package listeners;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import mobile.drivers.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;
import utilities.AppBugRecorder;
import utilities.FailureArtifacts;
import utilities.logsUtils;

import java.util.List;

public class FailureEvidenceListener implements IInvokedMethodListener {

    public static final String ARTIFACTS_COLLECTED = "failureArtifactsCollected";

    private static final String MMP_BUG = "MMP could not load";
    private static final By MMP_LOAD_ERROR = AppiumBy.xpath("//android.widget.TextView[@text='MMP could not load']");
    private static final By MMP_LOAD_ERROR_DETAILS = AppiumBy.xpath(
            "//android.widget.TextView[@text='MMP could not load']/following::android.widget.TextView[1]");

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        boolean testOrSetUp = method.isTestMethod() || method.getTestMethod().isBeforeMethodConfiguration();
        if (!testOrSetUp || result.getStatus() != ITestResult.FAILURE || !DriverFactory.hasDriver()) {
            return;
        }
        AppiumDriver driver = DriverFactory.getDriver();
        try {
            recordMmpBugIfShown(driver, result);
        } catch (RuntimeException e) {
            logsUtils.warn("Checking for '" + MMP_BUG + "' failed: " + e.getMessage());
        }
        try {
            FailureArtifacts.collect(driver, result.getName());
            result.setAttribute(ARTIFACTS_COLLECTED, true);
        } catch (RuntimeException e) {
            logsUtils.warn("Collecting failure artifacts failed: " + e.getMessage());
        }
    }

    private static void recordMmpBugIfShown(AppiumDriver driver, ITestResult result) {
        Throwable failure = result.getThrowable();
        if (failure != null && String.valueOf(failure.getMessage()).startsWith("Captello bug: " + MMP_BUG)) {
            return;
        }
        if (driver.findElements(MMP_LOAD_ERROR).isEmpty()) {
            return;
        }
        List<WebElement> details = driver.findElements(MMP_LOAD_ERROR_DETAILS);
        String appMessage = details.isEmpty() ? "" : details.get(0).getText();
        String step = "found when " + result.getMethod().getMethodName() + " failed: " + firstLine(failure);
        String record = AppBugRecorder.record(driver, MMP_BUG, step, appMessage, null);
        result.setThrowable(new AssertionError("Captello bug: " + record, failure));
    }

    private static String firstLine(Throwable failure) {
        if (failure == null || failure.getMessage() == null) {
            return "(no message)";
        }
        String line = failure.getMessage().lines().findFirst().orElse("");
        return line.length() > 200 ? line.substring(0, 200) + "..." : line;
    }
}
