Feature: Update hiker information
  As a registered hiker or administrator
  I want to update hiker information
  So that personal details and membership information remain accurate

  Scenario: A hiker updates their personal information
    Given a registered hiker is authenticated
    When the hiker submits valid updated personal information
    Then the system saves the updated information

  Scenario: An administrator changes a hiker's membership status
    Given an administrator is authenticated
    And the hiker exists
    When the administrator changes the hiker's membership status
    Then the system saves the new membership status

  Scenario: An administrator records organizer certification
    Given an administrator is authenticated
    And the hiker exists
    When the administrator records valid certification details and organizer level
    Then the system saves the certification number, issue date, expiry date, and level

  Scenario: An unauthorized user attempts to update hiker information
    Given a user is authenticated without permission to modify the requested fields
    When the user submits an unauthorized update
    Then the system rejects the update
    And the hiker's information remains unchanged
