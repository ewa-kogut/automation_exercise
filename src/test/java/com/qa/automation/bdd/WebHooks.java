package com.qa.automation.bdd;

import com.qa.automation.components.CookieBanner;
import com.qa.automation.config.Config;
import com.qa.automation.driver.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/** Starts a fresh browser before each scenario and closes it afterwards, like WebTestBase. */
public class WebHooks {

  @Before
  public void startBrowser() {
    WebDriver driver = DriverManager.startDriver();
    driver.get(Config.get("web.base.url"));
    // Same as WebTestBase: with block.ads=true the consent banner never appears.
    if (!Boolean.parseBoolean(Config.get("block.ads"))) {
      new CookieBanner(driver).acceptCookiesIfPresent();
    }
  }

  @After
  public void closeBrowser(Scenario scenario) {
    try {
      if (scenario.isFailed()) {
        byte[] screenshot =
            ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
        scenario.attach(screenshot, "image/png", scenario.getName());
      }
    } finally {
      DriverManager.quitDriver();
    }
  }
}
