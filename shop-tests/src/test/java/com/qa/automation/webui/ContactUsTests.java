package com.qa.automation.webui;

import static org.assertj.core.api.Assertions.assertThat;

import com.qa.automation.pages.ContactUsPage;
import com.qa.automation.pages.HomePage;
import com.qa.automation.testdata.TestAccountData;
import java.net.URISyntaxException;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

public class ContactUsTests extends WebTestBase {

  private static final String ATTACHMENT = "/files/contact-us-attachment.txt";
  private static final String SUCCESS_MESSAGE =
      "Success! Your details have been submitted successfully.";

  @Test
  @Tag("TC-06")
  @DisplayName("Should submit the Contact Us form with an attachment and go back home")
  void shouldSubmitContactUsForm() throws URISyntaxException {
    // Arrange
    HomePage homePage = new HomePage(driver);
    ContactUsPage contactUsPage = new ContactUsPage(driver);
    Path attachment = Path.of(ContactUsTests.class.getResource(ATTACHMENT).toURI());
    assertThat(homePage.isHomePageVisible()).as("Precondition: home page is visible").isTrue();

    // Act
    contactUsPage.openContactUsPage();
    String title = contactUsPage.getTitle();
    contactUsPage.fillForm(
        TestAccountData.NAME, TestAccountData.uniqueEmail(), "Test subject", "Test message");
    contactUsPage.attachFile(attachment);
    contactUsPage.submit();
    String successMessage = contactUsPage.getSuccessMessage();
    contactUsPage.goHome();

    // Assert
    assertThat(title).isEqualToIgnoringCase("Get In Touch");
    assertThat(successMessage).isEqualTo(SUCCESS_MESSAGE);
    assertThat(homePage.isHomePageVisible()).as("Home button should open the home page").isTrue();
  }
}
