package mobile.tests;

import mobile.actions.AppActions;
import mobile.pages.HomeScreen;
import mobile.pages.LoginScreen;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utilities.ConfigUtils;

import java.time.Duration;

public class LoginTest extends TestBase {

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        new AppActions(getDriver()).resetAppData();
        new LoginScreen(getDriver()).dismissSystemPromptIfShown(Duration.ofSeconds(20));
    }

    @Test(priority = 1, description = "User signs in with email and auth code and lands on the Events screen")
    public void userCanLoginSuccessfully() {
        String email = ConfigUtils.getAppUsername();
        String authCode = ConfigUtils.getAppPassword();
        Assert.assertNotNull(email, "Set APP_USERNAME in .env");
        Assert.assertNotNull(authCode, "Set APP_PASSWORD in .env");

        LoginScreen loginScreen = new LoginScreen(getDriver());
        Assert.assertTrue(loginScreen.isDisplayed(), "Sign-in screen was not shown");

        HomeScreen homeScreen = loginScreen.login(email, authCode);

        Assert.assertTrue(homeScreen.isDisplayed(), "Events screen was not shown after signing in");
    }
}
