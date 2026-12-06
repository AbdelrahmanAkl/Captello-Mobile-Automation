package mobile.pages;

import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class WebViewScreen extends BasePage {

    private final By pageHeading = By.cssSelector("h1");
    private final By submitButton = By.cssSelector("button[type='submit']");

    public WebViewScreen(AppiumDriver driver) {
        super(driver);
    }

    @Step("Read WebView heading")
    public String heading() {
        contextActions.switchToWebView();
        String text = elementActions.elementText(pageHeading);
        contextActions.switchToNative();
        return text;
    }

    @Step("Submit the WebView form")
    public void submit() {
        contextActions.switchToWebView();
        elementActions.tap(submitButton);
        contextActions.switchToNative();
    }
}
