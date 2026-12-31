package com.qa.automation.pages;

import com.qa.core.config.Timeouts;
import com.qa.core.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductDetailsPage extends BasePage {

  private final By name = By.cssSelector(".product-information h2");

  // The page has no data-qa or id attributes here, so the fields are found by their label text
  // rather than by position: a paragraph added or moved on the page cannot shift them.
  private final By category = byLabel("Category:");

  private final By price = By.cssSelector(".product-information > span > span");

  private final By availability = byLabel("Availability:");

  private final By condition = byLabel("Condition:");

  private final By brand = byLabel("Brand:");

  private final By writeYourReviewTab = By.cssSelector(".shop-details-tab a[href='#reviews']");

  private final By reviewNameInput = By.id("name");

  private final By reviewEmailInput = By.id("email");

  private final By reviewTextArea = By.id("review");

  private final By submitReviewButton = By.id("button-review");

  private final By reviewSuccessMessage = By.cssSelector("#review-section .alert-success");

  public ProductDetailsPage(WebDriver driver) {
    super(driver);
  }

  /** The paragraph in the product information box whose text starts with the given label. */
  private static By byLabel(String label) {
    return By.xpath(
        "//div[contains(@class, 'product-information')]/p[starts-with(normalize-space(), '"
            + label
            + "')]");
  }

  public String getName() {
    return getText(name);
  }

  public String getCategory() {
    return getText(category);
  }

  public String getPrice() {
    return getText(price);
  }

  public String getAvailability() {
    return getText(availability);
  }

  public String getCondition() {
    return getText(condition);
  }

  public String getBrand() {
    return getText(brand);
  }

  public boolean isWriteYourReviewVisible() {
    return isVisible(writeYourReviewTab, Timeouts.MEDIUM);
  }

  public String getWriteYourReviewTitle() {
    return getText(writeYourReviewTab);
  }

  public void submitReview(String name, String email, String review) {
    type(reviewNameInput, name);
    type(reviewEmailInput, email);
    type(reviewTextArea, review);
    click(submitReviewButton);
  }

  /** The site hides the message after 2 seconds, so read it right after submitting. */
  public String getReviewSuccessMessage() {
    return getText(reviewSuccessMessage);
  }
}
