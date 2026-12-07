Feature: Send hike reminders
  As the system
  I want to send reminders to confirmed hike participants
  So that they receive important information before the hike

  Scenario: Send hike details and a weather warning
    Given a non-cancelled hike is scheduled for the following day
    And confirmed participants exist
    And the weather service provides a forecast of rain or snow
    When the system sends the hike reminder
    Then confirmed participants receive the hike date, time, trail, and starting point
    And the reminder includes a weather warning

  Scenario: Send hike details when the weather service is unavailable
    Given a non-cancelled hike is scheduled for the following day
    And confirmed participants exist
    And the weather service is unavailable
    When the system sends the hike reminder
    Then confirmed participants receive the hike details
    And no weather warning is included

  Scenario: Retain reminders when email delivery fails
    Given a non-cancelled hike is scheduled for the following day
    And confirmed participants exist
    And the weather service is unavailable
    And the email service is unavailable
    When the system attempts to send reminders
    Then unsent reminders are retained for retry
