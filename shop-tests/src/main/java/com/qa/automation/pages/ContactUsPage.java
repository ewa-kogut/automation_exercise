package com.qa.automation.pages;

import com.qa.core.pages.BasePage;
import java.nio.file.Path;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * The Contact Us form. Submitting it opens a {@code confirm} dialog; after OK the page's own script
 * shows the success message and replaces the form with a Home button, without sending anything.
 */
public class ContactUsPage extends BasePage {

  private final By contactUsLink = By.cssSelector(".shop-menu a[href='/contact_us']");

  private final By title = By.cssSelector(".contact-form h2.title");

  private final By nameInput = By.cssSelector("[data-qa='name']");

  private final By emailInput = By.cssSelector("[data-qa='email']");

  private final By subjectInput = By.cssSelector("[data-qa='subject']");

  private final By messageInput = By.cssSelector("[data-qa='message']");

  private final By fileInput = By.name("upload_file");

  private final By submitButton = By.cssSelector("[data-qa='submit-button']");

  private final By successMessage = By.cssSelector(".contact-form .status");

  private final By homeButton = By.cssSelector("#form-section a[href='/']");

  public ContactUsPage(WebDriver driver) {
    super(driver);
  }

  public void openContactUsPage() {
    click(contactUsLink);
  }

  public String getTitle() {
    return getText(title);
  }

  public void fillForm(String name, String email, String subject, String message) {
    type(nameInput, name);
    type(emailInput, email);
    type(subjectInput, subject);
    type(messageInput, message);
  }

  public void attachFile(Path file) {
    waitForVisible(fileInput).sendKeys(file.toAbsolutePath().toString());
  }

  /** Clicks Submit and OK in the dialog that follows. */
  public void submit() {
    click(submitButton);
    acceptAlert();
  }

  public String getSuccessMessage() {
    return getText(successMessage);
  }

  public void goHome() {
    click(homeButton);
  }
}
