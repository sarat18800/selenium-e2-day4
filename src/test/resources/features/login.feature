# Gherkin: Feature / Background / Scenario / Scenario Outline / Examples / Tags
@ui @login @regression
Feature: User login
  As a registered customer
  I want to log in to the store
  So that I can place orders

  # Background runs before EVERY scenario in this file
  Background:
    Given the user is on the login page

  @smoke
  Scenario: Successful login with valid credentials
    When the user logs in with username "standard_user" and password "secret_sauce"
    Then the products page should be displayed
    And the cart should be empty

  Scenario: Locked out user cannot log in
    When the user logs in with username "locked_out_user" and password "secret_sauce"
    Then the error message "Epic sadface: Sorry, this user has been locked out." should be shown

  # Scenario Outline runs once per Examples row (3 runs)
  Scenario Outline: Login validation for different users
    When the user logs in with username "<username>" and password "<password>"
    Then the login result should be "<result>"

    Examples:
      | username        | password     | result  |
      | standard_user   | secret_sauce | success |
      | locked_out_user | secret_sauce | locked  |
      | invalid_user    | wrong_pass   | invalid |

  # @wip = work in progress -> excluded by the runner (tags = "not @wip")
  @wip
  Scenario: Password reset (not implemented yet)
    When the user clicks forgot password
