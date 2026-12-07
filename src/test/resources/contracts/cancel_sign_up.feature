Feature: Cancel a hike registration
  As a hiker
  I want to cancel my registration
  So that my place can become available to another hiker

  Scenario: Cancel a confirmed registration
    Given a hiker has a confirmed registration
    And the registration deadline has not been reached
    When the hiker cancels the registration
    Then the registration status becomes cancelled

  Scenario: Cancel a waitlisted registration
    Given a hiker is on a hike waitlist
    And the registration deadline has not been reached
    When the hiker cancels the registration
    Then the registration is removed from the active waitlist

  Scenario: Promote the first waitlisted hiker after a cancellation
    Given a confirmed registration is cancelled before the deadline
    And at least one hiker is waiting on the waitlist
    When the system processes the cancellation
    Then the first hiker on the waitlist receives the available place
    And the promoted hiker is notified

  Scenario: Reject cancellation after the registration deadline
    Given the registration deadline has been reached
    And a hiker has an active registration
    When the hiker attempts to cancel the registration
