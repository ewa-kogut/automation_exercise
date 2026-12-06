package com.qa.automation.bdd;

import static org.assertj.core.api.Assertions.assertThat;

import com.qa.automation.driver.DriverManager;
import com.qa.automation.pages.HomePage;
import com.qa.automation.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Arrays;

/**
 * Login steps for login.feature and account.feature. The feature files name only the case or "my
 * account", never an email or password, so real credentials stay out of the Cucumber and Allure
 * reports. "My account" is the account that {@link AccountSteps} created through the API.
 */
public class LoginSteps {

  private final LoginPage loginPage = new LoginPage(DriverManager.getDriver());

  private final HomePage homePage = new HomePage(DriverManager.getDriver());

  private final TestContext context;

  public LoginSteps(TestContext context) {
    this.context = context;
  }

  @Given("I am on the login page")
  public void openLoginPage() {
    loginPage.openLoginPage();
  }

  @When("I log in with valid credentials")
  public void logInWithValidCredentials() {
    loginPage.login(LoginPage.validEmail(), LoginPage.validPassword());
  }

  @When("^I log in with (unknown email|wrong password|unknown email and wrong password)$")
  public void logInWithInvalidCredentials(String caseName) {
    LoginPage.InvalidCredentials credentials = invalidCase(caseName);
    loginPage.login(credentials.email(), credentials.password());
  }

  @Then("I am logged in")
  public void assertLoggedIn() {
    assertThat(homePage.isLoggedIn())
        .as("User should be logged in after submitting valid credentials")
        .isTrue();
  }

  @When("I log in with my account")
  public void logInWithMyAccount() {
    loginPage.login(context.getEmail(), context.getPassword());
  }

  @Then("I am logged in as {string}")
  public void assertLoggedInAs(String name) {
    assertThat(homePage.isLoggedIn()).as("User should be logged in").isTrue();
    assertThat(homePage.getLoggedInText()).isEqualTo("Logged in as " + name);
  }

  @Then("I see the error {string}")
  public void assertErrorMessage(String message) {
    assertThat(loginPage.getErrorMessage()).isEqualTo(message);
  }

  @Then("I am not logged in")
  public void assertLoggedOut() {
    assertThat(homePage.isLoggedOut())
        .as("User should not be logged in after submitting invalid credentials")
        .isTrue();
  }

  private static LoginPage.InvalidCredentials invalidCase(String name) {
    return Arrays.stream(LoginPage.InvalidCredentials.values())
        .filter(c -> c.toString().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown case: " + name));
  }
}
