package com.qa.automation.components;

import com.qa.automation.config.Timeouts;
import com.qa.automation.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** The "Added!" dialog shown after Add to cart, the same on every page with products. */
public class CartModal extends BasePage {

  private final By modal = By.id("cartModal");

  private final By continueShoppingButton = By.cssSelector("#cartModal .close-modal");

  private final By viewCartLink = By.cssSelector("#cartModal a[href='/view_cart']");

  public CartModal(WebDriver driver) {
    super(driver);
  }

  public void continueShopping() {
    click(continueShoppingButton);
    isNotVisible(modal, Timeouts.MEDIUM);
  }

  public void viewCart() {
    click(viewCartLink);
  }
}
