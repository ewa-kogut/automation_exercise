package com.qa.core.extensions;

import com.epam.reportportal.service.ReportPortal;
import com.qa.core.config.Config;
import com.qa.core.driver.DriverManager;
import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Optional;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Saves a screenshot and the page HTML when a test fails, then rethrows the failure.
 *
 * <p>Runs before {@code @AfterEach}, so the browser is still open. The driver comes from {@link
 * DriverManager}. Files go to {@code target/screenshots}, and both are also attached to the Allure
 * report and, when the ReportPortal agent is enabled, logged to the ReportPortal test item.
 */
public class ScreenshotOnFailureExtension implements TestExecutionExceptionHandler {

  private static final Path OUTPUT_DIR = Path.of("target", "screenshots");
  private static final DateTimeFormatter TIMESTAMP =
      DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

  @Override
  public void handleTestExecutionException(ExtensionContext context, Throwable throwable)
      throws Throwable {
    Optional<WebDriver> driver = DriverManager.currentDriver();
    if (driver.isPresent()) {
      try {
        saveArtifacts(driver.get(), fileBaseName(context));
      } catch (Exception e) {
        throwable.addSuppressed(e);
      }
    }
    throw throwable;
  }

  private static void saveArtifacts(WebDriver driver, String baseName) throws IOException {
    Files.createDirectories(OUTPUT_DIR);

    byte[] screenshotBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    String html = driver.getPageSource();

    Path screenshot = OUTPUT_DIR.resolve(baseName + ".png");
    Files.write(screenshot, screenshotBytes);

    Path pageSource = OUTPUT_DIR.resolve(baseName + ".html");
    Files.writeString(pageSource, html, StandardCharsets.UTF_8);

    Allure.addAttachment(
        "Screenshot", "image/png", new ByteArrayInputStream(screenshotBytes), "png");
    Allure.addAttachment("Page source", "text/html", html, "html");

    // Does nothing when ReportPortal is disabled (rp.enable=false).
    Date now = new Date();
    String url = driver.getCurrentUrl();
    ReportPortal.emitLog("Screenshot: " + url, "ERROR", now, screenshot.toFile());
    ReportPortal.emitLog("Page source", "ERROR", now, pageSource.toFile());

    // CI logs have no screenshot or HTML (they are not uploaded), so the title, or a note about the
    // site's overload page, which may have no title, shows whether the site or the test failed.
    String page = isOverloadPage(html) ? "SITE OVERLOADED (queue full)" : driver.getTitle();
    System.out.printf(
        "Test failed at %s%n  page: %s%n  screenshot: %s%n  page source: %s%n",
        url, page, screenshot.toAbsolutePath(), pageSource.toAbsolutePath());
  }

  /** {@code overload.page.text} is a text found only on the site's overload page; optional. */
  private static boolean isOverloadPage(String html) {
    String overloadText = Config.get("overload.page.text");
    return overloadText != null && !overloadText.isBlank() && html.contains(overloadText.trim());
  }

  private static String fileBaseName(ExtensionContext context) {
    String testName =
        context.getRequiredTestClass().getSimpleName()
            + "_"
            + context.getRequiredTestMethod().getName()
            + "_"
            + context.getDisplayName();
    return testName.replaceAll("[^A-Za-z0-9._-]+", "_")
        + "_"
        + LocalDateTime.now().format(TIMESTAMP);
  }
}
