Feature: Account
  Changes made to an account through the API are visible when the user logs in through the UI.

  Background:
    Given I am a registered user through the API
    And I am on the login page

  @BDD-03
  Scenario: Login with an account deleted through the API
    Given I delete my account through the API
    When I log in with my account
    Then I see the error "Your email or password is incorrect!"
    And I am not logged in

  @BDD-04
  Scenario: Login with a name changed through the API
    Given I change the name of my account to "Anna Updated" through the API
    When I log in with my account
    Then I am logged in as "Anna Updated"
