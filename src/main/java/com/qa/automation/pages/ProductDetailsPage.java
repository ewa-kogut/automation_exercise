package com.qa.automation.pages;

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
}
