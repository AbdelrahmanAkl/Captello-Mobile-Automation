package mobile.actions;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.remote.SupportsContextSwitching;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.WebDriverWait;
import utilities.logsUtils;

import java.time.Duration;
import java.util.Set;

public class ContextActions {

    public static final String NATIVE = "NATIVE_APP";

    private final AppiumDriver driver;
    private final Duration timeout = Duration.ofSeconds(30);

    public ContextActions(AppiumDriver driver) {
        this.driver = driver;
    }

    private SupportsContextSwitching contexts() {
        return (SupportsContextSwitching) driver;
    }

    public Set<String> availableContexts() {
        return contexts().getContextHandles();
    }

    public String currentContext() {
        return contexts().getContext();
    }

    public void switchToNative() {
        if (!NATIVE.equals(currentContext())) {
            contexts().context(NATIVE);
            logsUtils.info("Switched to " + NATIVE);
        }
    }

    public void switchToWebView() {
        String webView = waitForWebViewContext();
        contexts().context(webView);
        logsUtils.info("Switched to " + webView);
    }

    public void switchToWebView(String nameContains) {
        String webView = new WebDriverWait(driver, timeout).until(d ->
                availableContexts().stream()
                        .filter(c -> c.startsWith("WEBVIEW") && c.contains(nameContains))
                        .findFirst()
                        .orElse(null));
        contexts().context(webView);
        logsUtils.info("Switched to " + webView);
    }

    private String waitForWebViewContext() {
        try {
            return new WebDriverWait(driver, timeout).until(d ->
                    availableContexts().stream()
                            .filter(c -> c.startsWith("WEBVIEW"))
                            .findFirst()
                            .orElse(null));
        } catch (TimeoutException e) {
            throw new TimeoutException("No WEBVIEW context appeared. Available: " + availableContexts()
                    + ". Is WebView debugging enabled in this app build?", e);
        }
    }
}
