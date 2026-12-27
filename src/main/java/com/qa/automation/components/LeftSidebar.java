package com.qa.automation.components;

import com.qa.automation.config.Timeouts;
import com.qa.automation.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** The Category and Brands lists on the left of the home, products, category and brand pages. */
public class LeftSidebar extends BasePage {

  private final By categoryList = By.id("accordian");

  private final By brandList = By.cssSelector(".brands_products .brands-name");

  public LeftSidebar(WebDriver driver) {
    super(driver);
  }

  public boolean isCategoryListVisible() {
    return isVisible(categoryList, Timeouts.MEDIUM);
  }

  public boolean isBrandListVisible() {
    return isVisible(brandList, Timeouts.MEDIUM);
  }

  /**
   * Expands a main category (e.g. Women) and opens one of its sub-categories (e.g. Tops). Women and
   * Kids both have a "Dress", so the sub-category is looked up inside its main category.
   */
  public void openCategory(String category, String subCategory) {
    click(By.cssSelector("#accordian a[href='#" + category + "']"));
    click(By.xpath("//div[@id='" + category + "']//a[normalize-space() = '" + subCategory + "']"));
  }

  public void openBrand(String brand) {
    click(brandLink(brand));
  }

  /** The number in brackets next to the brand name, e.g. 6 for "(6) Polo". */
  public int getBrandProductCount(String brand) {
    String count = getText(By.cssSelector(brandLinkSelector(brand) + " span"));
    return Integer.parseInt(count.replaceAll("\\D", ""));
  }

  private static By brandLink(String brand) {
    return By.cssSelector(brandLinkSelector(brand));
  }

  private static String brandLinkSelector(String brand) {
    return ".brands-name a[href='/brand_products/" + brand + "']";
  }
}
