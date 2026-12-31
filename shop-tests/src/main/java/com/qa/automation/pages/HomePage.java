package com.qa.automation.pages;

import com.qa.core.config.Timeouts;
import com.qa.core.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

  private final By slider = By.id("slider");

  private final By loggedInUser = By.xpath("//a[contains(normalize-space(), 'Logged in as')]");

  private final By logoutLink = By.cssSelector(".shop-menu a[href='/logout']");

  private final By deleteAccountLink = By.cssSelector(".shop-menu a[href='/delete_account']");

  private final By recommendedItemsTitle = By.cssSelector(".recommended_items h2.title");

  private final By recommendedCarousel = By.id("recommended-item-carousel");

  // The carousel shows one slide (".item.active") at a time and changes it every few seconds.
  private final By shownRecommendedName =
      By.cssSelector("#recommended-item-carousel .item.active .productinfo p");

  private final By shownRecommendedAddToCart =
      By.cssSelector("#recommended-item-carousel .item.active .add-to-cart");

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

  /** Hovering scrolls the carousel at the bottom of the page into view. */
  public boolean isRecommendedItemsVisible() {
    hover(recommendedCarousel);
    return isVisible(recommendedItemsTitle, Timeouts.MEDIUM);
  }

  public String getRecommendedItemsTitle() {
    return getText(recommendedItemsTitle);
  }

  /**
   * Adds the first product of the slide that is shown and returns its name. The mouse stays on the
   * carousel, which pauses it, so the slide cannot change between reading the name and clicking.
   */
  public String addShownRecommendedProductToCart() {
    hover(recommendedCarousel);
    String name = getText(shownRecommendedName);
    click(shownRecommendedAddToCart);
    return name;
  }
}
