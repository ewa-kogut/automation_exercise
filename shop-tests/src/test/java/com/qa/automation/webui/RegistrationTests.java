package com.qa.automation.webui;

import static com.qa.automation.testdata.TestAccountData.NAME;
import static com.qa.automation.testdata.TestAccountData.PASSWORD;
import static org.assertj.core.api.Assertions.assertThat;

import com.qa.automation.api.TestAccountCleanup;
import com.qa.automation.pages.HomePage;
import com.qa.automation.pages.LoginPage;
import com.qa.automation.pages.SignupPage;
import com.qa.automation.testdata.TestAccountData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

public class RegistrationTests extends WebTestBase {

  private final String email = TestAccountData.uniqueEmail();

  /** The test deletes the account itself, so this only matters when it fails before that step. */
  @AfterEach
  void deleteTestAccount() {
    TestAccountCleanup.deleteAccount(email, PASSWORD);
  }

  @Test
  @Tag("TC-01")
  @DisplayName("Should register a new user, then delete the account")
  void shouldRegisterAndDeleteUser() {
    // Arrange
    LoginPage loginPage = new LoginPage(driver);
    SignupPage signupPage = new SignupPage(driver);
    HomePage homePage = new HomePage(driver);
    loginPage.openLoginPage();
    assertThat(loginPage.isSignupFormVisible())
        .as("Precondition: the signup form is visible")
        .isTrue();

    // Act
    loginPage.signup(NAME, email);
    String accountInformationHeader = signupPage.getAccountInformationHeader();
    signupPage.fillAccountInformation(PASSWORD);
    signupPage.fillAddressInformation();
    signupPage.clickCreateAccount();

    // Assert
    assertThat(accountInformationHeader).isEqualTo("ENTER ACCOUNT INFORMATION");
    assertThat(signupPage.getAccountCreatedHeader()).isEqualTo("ACCOUNT CREATED!");
    signupPage.clickContinue();
    assertThat(homePage.getLoggedInText()).isEqualTo("Logged in as " + NAME);
    homePage.deleteAccount();
    assertThat(signupPage.getAccountDeletedHeader()).isEqualTo("ACCOUNT DELETED!");
    signupPage.clickContinue();
    assertThat(homePage.isLoggedOut())
        .as("'Logged in as' should disappear after the account is deleted")
        .isTrue();
  }
}
