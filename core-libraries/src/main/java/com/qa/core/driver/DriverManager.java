package com.qa.core.driver;

import java.util.Optional;
import org.openqa.selenium.WebDriver;

/** Holds the WebDriver of the current test thread, so framework code can reach it. */
public final class DriverManager {

  private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
  private static final ThreadLocal<Downloads> DOWNLOADS = new ThreadLocal<>();

  private DriverManager() {}

  public static WebDriver startDriver() {
    Downloads downloads = new Downloads(DriverFactory.isGrid());
    WebDriver driver = DriverFactory.createDriver(downloads.directory());
    DRIVER.set(driver);
    DOWNLOADS.set(downloads);
    return driver;
  }

  public static WebDriver getDriver() {
    return currentDriver()
        .orElseThrow(() -> new IllegalStateException("No WebDriver started for this thread"));
  }

  public static Optional<WebDriver> currentDriver() {
    return Optional.ofNullable(DRIVER.get());
  }

  /** Files downloaded by the browser of the current test thread. */
  public static Downloads getDownloads() {
    return Optional.ofNullable(DOWNLOADS.get())
        .orElseThrow(() -> new IllegalStateException("No WebDriver started for this thread"));
  }

  public static void quitDriver() {
    WebDriver driver = DRIVER.get();
    if (driver != null) {
      try {
        driver.quit();
        DOWNLOADS.get().deleteDirectoryIfEmpty();
      } finally {
        DRIVER.remove();
        DOWNLOADS.remove();
      }
    }
  }
}
