# Data Table: many values passed to ONE step
@ui @cart @regression
Feature: Shopping cart

  Scenario: Add multiple products to cart
    Given the user is logged in as "standard_user"
    When the user adds the following products to the cart
      | product               |
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    Then the cart badge should show 2
