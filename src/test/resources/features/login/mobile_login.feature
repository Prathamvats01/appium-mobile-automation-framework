@mobile @login
Feature: Mobile App Login — Sauce Labs Demo App
  As a mobile app user
  I want to authenticate with valid credentials
  So that I can browse the product catalogue

  Background:
    Given the app is launched and login screen is visible

  @smoke @regression
  Scenario: Successful login with standard user
    When the user logs in with valid mobile credentials
    Then the products screen should be displayed

  @regression
  Scenario Outline: Login with different valid user types
    When the user logs in with mobile username "<username>" and password "<password>"
    Then the products screen should be displayed

    Examples:
      | username       | password     |
      | standard_user  | secret_sauce |
      | problem_user   | secret_sauce |

  @regression @negative
  Scenario Outline: Login with invalid credentials shows error
    When the user attempts mobile login with username "<username>" and password "<password>"
    Then the mobile login error should contain "<error>"
    And the user should remain on the mobile login screen

    Examples:
      | username      | password      | error                                      |
      | invalid_user  | secret_sauce  | Username and password do not match         |
      | standard_user | wrong_pass    | Username and password do not match         |
      |               | secret_sauce  | Username is required                       |
      | standard_user |               | Password is required                       |

  @regression @negative
  Scenario: Locked out user cannot login
    When the user attempts mobile login with username "locked_out_user" and password "secret_sauce"
    Then the mobile login error should contain "Sorry, this user has been locked out"
    And the user should remain on the mobile login screen
