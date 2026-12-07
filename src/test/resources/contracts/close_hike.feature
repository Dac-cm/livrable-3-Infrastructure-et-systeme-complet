Feature: Close a hike
  As the system
  I want to close hikes when their registration deadline is reached
  So that no further registrations or cancellations can occur

  Scenario: Close a hike after its registration deadline
    Given a hike has not been cancelled
    And its registration deadline has been reached
    When the system closes the hike
    Then the hike status becomes closed
    And new sign-ups and cancellations are no longer accepted
    And the status transition and its time are recorded

  Scenario: Close a full hike and preserve its capacity information
    Given a hike is full and has not been cancelled
    And its registration deadline has been reached
    When the system closes the hike
    Then the hike status becomes closed
    And the hike's capacity information is preserved
