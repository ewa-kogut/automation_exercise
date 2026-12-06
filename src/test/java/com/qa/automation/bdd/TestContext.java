package com.qa.automation.bdd;

import java.util.UUID;

/** Account data of one scenario; Cucumber passes the same instance to every step class. */
public class TestContext {
  private final String email = "test-" + UUID.randomUUID() + "@example.com";
  private final String password = "Password123!";
  private String accountName = "Test User";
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
