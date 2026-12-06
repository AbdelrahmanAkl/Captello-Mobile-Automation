package mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

import java.time.Duration;

import static mobile.actions.Locators.text;

public class LoginScreen extends BasePage {

    private final By logo = AppiumBy.accessibilityId("Captello");
    private final By welcomeText = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.TextView\").textStartsWith(\"Welcome\")");
    private final By emailField = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.EditText\").instance(0)");
    private final By continueButton = text("Continue");
    private final By qrCodeButton = text("Sign in using QR code");
    private final By ssoButton = text("Single Sign-On");
    private final By createAccountLink = text("Create account.");
    private final By registerExhibitorButton = text("Register as an exhibitor");
    private final By contactSupportLink = text("Contact support.");

    public LoginScreen(AppiumDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        long deadline = System.currentTimeMillis() + Duration.ofSeconds(30).toMillis();
        while (System.currentTimeMillis() < deadline) {
            dismissSystemPromptIfShown(Duration.ofSeconds(1));
            if (isDisplayed(Duration.ofSeconds(2))) {
                return true;
            }
        }
        return false;
    }

    public boolean isDisplayed(Duration timeout) {
        return elementActions.isElementDisplayed(emailField, timeout);
    }

    public boolean isLogoDisplayed() {
        return elementActions.isElementDisplayed(logo);
    }

    public String welcomeText() {
        return elementActions.elementText(welcomeText);
    }

    public boolean areSignInOptionsDisplayed() {
        return elementActions.isElementDisplayed(continueButton)
                && elementActions.isElementDisplayed(qrCodeButton)
                && elementActions.isElementDisplayed(ssoButton);
    }

    public boolean areFooterLinksDisplayed() {
        return elementActions.isElementDisplayed(createAccountLink)
                && elementActions.isElementDisplayed(registerExhibitorButton)
                && elementActions.isElementDisplayed(contactSupportLink);
    }

    public boolean isContinueEnabled() {
        return elementActions.findElement(continueButton).isEnabled();
    }

    @Step("Enter email {email}")
    public LoginScreen enterEmail(String email) {
        elementActions.tap(emailField);
        elementActions.typeAndHideKeyboard(emailField, email);
        return this;
    }

    @Step("Tap Continue")
    public AuthCodeScreen tapContinue() {
        elementActions.tap(continueButton);
        return new AuthCodeScreen(driver);
    }

    @Step("Sign in as {email}")
    public HomeScreen login(String email, String authCode) {
        return enterEmail(email)
                .tapContinue()
                .enterAuthCode(authCode)
                .tapContinue()
                .waitUntilShown(Duration.ofSeconds(60));
    }

    @Step("Tap Sign in using QR code")
    public void tapSignInWithQrCode() {
        elementActions.tap(qrCodeButton);
    }

    @Step("Tap Single Sign-On")
    public void tapSingleSignOn() {
        elementActions.tap(ssoButton);
    }

    @Step("Tap Create account")
    public void tapCreateAccount() {
        elementActions.tap(createAccountLink);
    }

    @Step("Tap Register as an exhibitor")
    public void tapRegisterAsExhibitor() {
        elementActions.tap(registerExhibitorButton);
    }

    @Step("Tap Contact support")
    public void tapContactSupport() {
        elementActions.tap(contactSupportLink);
    }
}
