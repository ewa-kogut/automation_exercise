package com.qa.automation.bdd;

import static com.qa.automation.api.ApiAssertions.assertApiResponse;

import com.qa.automation.api.TestAccountCleanup;
import com.qa.automation.api.clients.AccountApiClient;
import com.qa.automation.testdata.TestAccountData;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;

/**
 * Steps that prepare the scenario's account through the API. The account's email, password and
 * name live in {@link TestContext}, which the login steps read too.
 */
public class AccountSteps {

  private final AccountApiClient accountApiClient = new AccountApiClient();

  private final TestContext context;

  public AccountSteps(TestContext context) {
    this.context = context;
  }

  @Given("I am a registered user through the API")
  public void createAccount() {
    // Before the request: if the account is created but the assertion fails, it is still deleted.
    context.markAccountCreated();
    assertApiResponse(
        accountApiClient.createAccount(
            TestAccountData.accountData(
                context.getAccountName(), context.getEmail(), context.getPassword())),
        201,
        "User created!");
  }

  @Given("I delete my account through the API")
  public void deleteAccount() {
    assertApiResponse(
        accountApiClient.deleteAccount(context.getEmail(), context.getPassword()),
        200,
        "Account deleted!");
  }

  @Given("I change the name of my account to {string} through the API")
  public void changeName(String newName) {
    assertApiResponse(
        accountApiClient.updateAccount(
            TestAccountData.accountData(newName, context.getEmail(), context.getPassword())),
        200,
        "User updated!");
    context.setAccountName(newName);
  }

  /**
   * Runs after every scenario, but calls the API only when the scenario created an account. A 404
   * is fine: the scenario may have deleted the account itself.
   */
  @After
  public void cleanUpAccount() {
    if (context.isAccountCreated()) {
      TestAccountCleanup.deleteAccount(context.getEmail(), context.getPassword());
    }
  }
}
