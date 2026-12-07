Feature: Browse hikes
  As a visitor or registered hiker
  I want to browse available hikes
  So that I can find hikes that match my preferences and skill level

  Scenario: A visitor browses open hikes
    Given open hikes exist in the system
    When a visitor browses hikes
    Then the system displays open hikes sorted by date
    And each hike shows its title, date, time, trail, organizer, and remaining capacity

  Scenario: A user searches hikes by different criteria
    Given open hikes exist in the system
    When a user searches by trail name, date, or difficulty
    Then the system displays hikes matching the selected criteria

  Scenario: An authenticated hiker sees hikes matching their skill level
    Given a hiker is authenticated
    When the hiker browses open hikes
    Then the system indicates which hikes match the hiker's skill level
