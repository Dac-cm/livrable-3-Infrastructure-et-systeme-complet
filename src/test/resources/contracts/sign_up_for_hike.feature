Feature: Sign up for a hike
  As an authenticated hiker
  I want to sign up for a hike
  So that I can participate in hiking events

  Scenario: Sign up when a place is available
    Given an authenticated hiker has active membership
    And the hiker's skill level is eligible for an open hike
    And the hike has an available place
    When the hiker signs up for the hike
    Then the registration is confirmed
    And a confirmation email is sent

  Scenario: Join the waitlist when a hike is full
    Given an authenticated hiker has active membership
    And the hiker is eligible for a full hike
    When the hiker signs up for the hike
    Then the registration is added to the end of the waitlist
    And the hiker receives their waitlist position

  Scenario: Reject sign-up for inactive membership or insufficient skill
    Given a hiker has inactive membership or an insufficient skill level
    When the hiker attempts to sign up for a hike
