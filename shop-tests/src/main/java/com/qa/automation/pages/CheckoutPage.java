package com.qa.automation.pages;

import com.qa.core.pages.BasePage;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutPage extends BasePage {

  private final By deliveryAddress = By.id("address_delivery");

  private final By invoiceAddress = By.id("address_invoice");

  private final By deliveryAddressLines =
      By.cssSelector("#address_delivery li:not(.address_title)");

  private final By invoiceAddressLines =
      By.cssSelector("#address_invoice li:not(.address_title)");

  private final By productNames = By.cssSelector("#cart_info .cart_description h4 a");

  // The total row has no id or class, and product rows share the price class, so the row is found
  // by its "Total Amount" label rather than by being the last one.
  private final By totalAmount =
      By.xpath(
          "//*[@id='cart_info']//tr[.//b[normalize-space()='Total Amount']]"
              + "//*[contains(@class, 'cart_total_price')]");

  private final By commentInput = By.cssSelector("textarea[name='message']");

  private final By placeOrderLink = By.cssSelector("a[href='/payment']");

  public CheckoutPage(WebDriver driver) {
    super(driver);
  }

  public String getDeliveryAddress() {
    return getText(deliveryAddress);
  }

  public String getInvoiceAddress() {
    return getText(invoiceAddress);
  }

  /** The address lines without the "Your delivery address" title. */
  public List<String> getDeliveryAddressLines() {
    return getTexts(deliveryAddressLines);
  }

  /** The address lines without the "Your billing address" title. */
  public List<String> getInvoiceAddressLines() {
    return getTexts(invoiceAddressLines);
  }

  public List<String> getProductNames() {
    return getTexts(productNames);
  }

  public String getTotalAmount() {
    return getText(totalAmount);
  }

  public void placeOrder(String comment) {
    type(commentInput, comment);
    click(placeOrderLink);
  }
}
