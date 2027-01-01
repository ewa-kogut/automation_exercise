package com.qa.core.pages;

import com.qa.core.config.Timeouts;
import com.qa.core.driver.DriverManager;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class BasePage {

  private static final Duration ANIMATION_POLL_INTERVAL = Duration.ofMillis(200);

  protected final WebDriver driver;

  protected BasePage(WebDriver driver) {
    this.driver = driver;
  }

  protected WebElement waitForVisible(By locator) {
    return waitForVisible(locator, Timeouts.MEDIUM);
  }

  protected WebElement waitForVisible(By locator, Duration timeout) {
    return new WebDriverWait(driver, timeout)
        .until(ExpectedConditions.visibilityOfElementLocated(locator));
  }

  protected WebElement waitForClickable(By locator) {
    return new WebDriverWait(driver, Timeouts.MEDIUM)
        .until(ExpectedConditions.elementToBeClickable(locator));
  }

  protected boolean isVisible(By locator, Duration timeout) {
    try {
      waitForVisible(locator, timeout);
      return true;
    } catch (TimeoutException e) {
      return false;
    }
  }

  /** Returns as soon as the element is absent or hidden, without waiting for the full timeout. */
  protected boolean isNotVisible(By locator, Duration timeout) {
    try {
      return new WebDriverWait(driver, timeout)
          .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    } catch (TimeoutException e) {
      return false;
    }
  }

  /** Returns false when neither element becomes visible within the timeout. */
  protected boolean isEitherVisible(By first, By second, Duration timeout) {
    try {
      return new WebDriverWait(driver, timeout)
          .until(
              ExpectedConditions.or(
                  ExpectedConditions.visibilityOfElementLocated(first),
                  ExpectedConditions.visibilityOfElementLocated(second)));
    } catch (TimeoutException e) {
      return false;
    }
  }

  /** Counts the visible elements right now, without waiting. */
  protected int countVisible(By locator) {
    return (int) driver.findElements(locator).stream().filter(WebElement::isDisplayed).count();
  }

  protected void click(By locator) {
    waitForClickable(locator).click();
  }

  /** For an element that moves during an animation: a click too early can land next to it. */
  protected void clickWhenNotMoving(By locator) {
    AtomicReference<Rectangle> lastPosition = new AtomicReference<>();
    new WebDriverWait(driver, Timeouts.MEDIUM, ANIMATION_POLL_INTERVAL)
        .until(
            ignored -> {
              Rectangle position = waitForVisible(locator).getRect();
              return position.equals(lastPosition.getAndSet(position));
            });
    click(locator);
  }

  /** Waits for a JavaScript {@code alert} or {@code confirm} dialog and clicks OK. */
  protected void acceptAlert() {
    new WebDriverWait(driver, Timeouts.MEDIUM).until(ExpectedConditions.alertIsPresent()).accept();
  }

  protected void hover(By locator) {
    new Actions(driver).moveToElement(waitForVisible(locator)).perform();
  }

  protected void type(By locator, String text) {
    WebElement element = waitForVisible(locator);
    element.clear();
    element.sendKeys(text);
  }

  protected void selectByText(By locator, String text) {
    new Select(waitForVisible(locator)).selectByVisibleText(text);
  }

  protected String getText(By locator) {
    return waitForVisible(locator).getText();
  }

  /** Waits for a file that the browser is downloading and returns its text. */
  protected String readDownloadedFile(String fileName) {
    return DriverManager.getDownloads().readText(driver, fileName);
  }

  protected List<String> getTexts(By locator) {
    return new WebDriverWait(driver, Timeouts.MEDIUM)
        .until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator))
        .stream()
        .map(WebElement::getText)
        .toList();
  }

  /** Reads an HTML attribute of every matching element, in page order. */
  protected List<String> getAttributes(By locator, String attribute) {
    return new WebDriverWait(driver, Timeouts.MEDIUM)
        .until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator))
        .stream()
        .map(element -> element.getDomAttribute(attribute))
        .toList();
  }
}
