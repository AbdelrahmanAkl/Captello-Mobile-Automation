package mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

import static mobile.actions.Locators.text;
import static mobile.actions.Locators.textContains;

public class AuthCodeScreen extends BasePage {

    private final By heading = text("Sign in with email");
    private final By authCodePrompt = textContains("Have an auth code for");
    private final By authCodeField = AppiumBy.xpath("//android.widget.EditText[@password='true']");
    private final By continueButton = text("Continue");
    private final By forgotAuthCodeLink = text("Forgot Auth Code?");
    private final By sendOneTimePasscodeButton = text("Send one-time passcode");
    private final By backToSignInButton = text("Back to sign in");

    public AuthCodeScreen(AppiumDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return elementActions.isElementDisplayed(heading) && elementActions.isElementDisplayed(authCodeField);
    }

    public boolean isPromptDisplayed() {
        return elementActions.isElementDisplayed(authCodePrompt);
    }

    public boolean isContinueEnabled() {
        return elementActions.findElement(continueButton).isEnabled();
    }

    @Step("Enter auth code")
    public AuthCodeScreen enterAuthCode(String authCode) {
        elementActions.tap(authCodeField);
        elementActions.typeAndHideKeyboard(authCodeField, authCode);
        return this;
    }

    @Step("Tap Continue")
    public HomeScreen tapContinue() {
        elementActions.tap(continueButton);
        return new HomeScreen(driver);
    }

    @Step("Tap Forgot Auth Code")
    public void tapForgotAuthCode() {
        elementActions.tap(forgotAuthCodeLink);
    }

    @Step("Tap Send one-time passcode")
    public void tapSendOneTimePasscode() {
        elementActions.tap(sendOneTimePasscodeButton);
    }

    @Step("Tap Back to sign in")
    public LoginScreen tapBackToSignIn() {
        elementActions.tap(backToSignInButton);
        return new LoginScreen(driver);
    }
}
