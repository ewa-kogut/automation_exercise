package com.qa.automation.bdd;

import com.qa.automation.testdata.TestAccountData;

/** Account data of one scenario; Cucumber passes the same instance to every step class. */
public class TestContext {
  private final String email = TestAccountData.uniqueEmail();
  private final String password = TestAccountData.PASSWORD;
  private String accountName = TestAccountData.NAME;
  private boolean accountCreated;

  public String getEmail() {
    return email;
  }

  public String getPassword() {
    return password;
  }

  public String getAccountName() {
    return accountName;
  }

  public void setAccountName(String accountName) {
    this.accountName = accountName;
  }

  /** True once a step has asked the API for the account, so the cleanup hook deletes it. */
  public boolean isAccountCreated() {
    return accountCreated;
  }

  public void markAccountCreated() {
    accountCreated = true;
  }
}
