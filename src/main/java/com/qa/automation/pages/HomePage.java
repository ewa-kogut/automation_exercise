package com.qa.automation.pages;

import com.qa.automation.config.Timeouts;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

  private final By slider = By.id("slider");

  private final By loggedInUser = By.xpath("//a[contains(normalize-space(), 'Logged in as')]");

  private final By logoutLink = By.cssSelector(".shop-menu a[href='/logout']");

  private final By deleteAccountLink = By.cssSelector(".shop-menu a[href='/delete_account']");

  public HomePage(WebDriver driver) {
    super(driver);
  }

  /** The carousel at the top is only on the home page. */
  public boolean isHomePageVisible() {
    return isVisible(slider, Timeouts.MEDIUM);
  }

  public boolean isLoggedIn() {
    return isVisible(loggedInUser, Timeouts.MEDIUM);
  }

  public boolean isLoggedOut() {
    return isNotVisible(loggedInUser, Timeouts.MEDIUM);
  }

  public String getLoggedInText() {
    return getText(loggedInUser);
  }

  public void logout() {
    click(logoutLink);
  }

  public void deleteAccount() {
    click(deleteAccountLink);
  }
}
