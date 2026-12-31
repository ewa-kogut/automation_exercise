Feature: Login
  A registered user can log in, and wrong credentials are rejected.

  Background:
    Given I am on the login page

  @BDD-01
  Scenario: Login with valid credentials
    When I log in with valid credentials
    Then I am logged in

  @BDD-02
  Scenario Outline: Login with invalid credentials - <case>
    When I log in with <case>
    Then I see the error "Your email or password is incorrect!"
    And I am not logged in

    Examples:
      | case                             |
      | unknown email                    |
      | wrong password                   |
      | unknown email and wrong password |
