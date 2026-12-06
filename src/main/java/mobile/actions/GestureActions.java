package mobile.actions;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.List;

public class GestureActions {

    private final AppiumDriver driver;

    public GestureActions(AppiumDriver driver) {
        this.driver = driver;
    }

    public enum Direction { UP, DOWN, LEFT, RIGHT }

    public void swipe(Point start, Point end, Duration duration) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), start.getX(), start.getY()))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(finger.createPointerMove(duration, PointerInput.Origin.viewport(), end.getX(), end.getY()))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(swipe));
    }

    public void scroll(Direction direction) {
        Dimension size = driver.manage().window().getSize();
        int centerX = size.getWidth() / 2;
        int centerY = size.getHeight() / 2;
        int top = (int) (size.getHeight() * 0.25);
        int bottom = (int) (size.getHeight() * 0.75);
        int left = (int) (size.getWidth() * 0.15);
        int right = (int) (size.getWidth() * 0.85);

        switch (direction) {
            case DOWN -> swipe(new Point(centerX, bottom), new Point(centerX, top), Duration.ofMillis(600));
            case UP -> swipe(new Point(centerX, top), new Point(centerX, bottom), Duration.ofMillis(600));
            case LEFT -> swipe(new Point(right, centerY), new Point(left, centerY), Duration.ofMillis(400));
            case RIGHT -> swipe(new Point(left, centerY), new Point(right, centerY), Duration.ofMillis(400));
        }
    }

    public WebElement scrollToElement(By locator, Direction direction, int maxSwipes) {
        for (int i = 0; i <= maxSwipes; i++) {
            List<WebElement> found = driver.findElements(locator);
            if (!found.isEmpty() && found.get(0).isDisplayed()) {
                return found.get(0);
            }
            scroll(direction);
        }
        throw new org.openqa.selenium.NoSuchElementException("Element not found after " + maxSwipes + " swipes: " + locator);
    }

    public void longPress(By locator, Duration holdFor) {
        WebElement element = driver.findElement(locator);
        Point center = center(element);
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence press = new Sequence(finger, 1)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), center.getX(), center.getY()))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(finger.createPointerMove(holdFor, PointerInput.Origin.viewport(), center.getX(), center.getY()))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(press));
    }

    public void tapAt(int x, int y) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(tap));
    }

    private Point center(WebElement element) {
        Point location = element.getLocation();
        Dimension size = element.getSize();
        return new Point(location.getX() + size.getWidth() / 2, location.getY() + size.getHeight() / 2);
    }
}
