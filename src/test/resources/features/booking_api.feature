# API testing (RestAssured) driven from Gherkin. No browser opens for @api.
@api @regression
Feature: Booking API (RestAssured)

  @smoke
  Scenario: Create a booking and read it back
    Given a booking is created for "Sarat" with total price 250
    When the booking is fetched by id
    Then the response status should be 200
    And the booking first name should be "Sarat" and total price 250

  Scenario Outline: Create bookings with different data
    Given a booking is created for "<name>" with total price <price>
    When the booking is fetched by id
    Then the booking first name should be "<name>" and total price <price>

    Examples:
      | name  | price |
      | Ravi  | 100   |
      | Priya | 500   |

  Scenario: Fetch a booking that does not exist
    When booking id 999999999 is fetched
    Then the response status should be 404
