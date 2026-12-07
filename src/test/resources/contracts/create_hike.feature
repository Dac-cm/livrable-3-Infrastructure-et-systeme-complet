Feature: Create a hike
  As an approved organizer
  I want to create a hike
  So that members can register for it

  Scenario: Successfully create a hike
    Given an approved organizer has a certification valid on the hike date
    And the organizer's level is sufficient for the hike difficulty
    And the selected NCC trail permits hiking during the selected season
    And all required hike details are valid
    And the registration deadline is within the permitted two-week period before the hike
    When the organizer submits the hike details
    Then the system creates the hike with a unique identifier
    And the hike status is open
    And the system records the creating organizer

  Scenario: Reject creation on a prohibited trail
    Given an approved organizer has a certification valid on the hike date
    And the organizer's level is sufficient for the hike difficulty
    And all required hike details are valid
    And the registration deadline is within the permitted two-week period before the hike
    And the selected trail is not permitted for the proposed hike
    When the organizer submits the hike details
    Then the system rejects hike creation

  Scenario: Reject creation with expired or insufficient organizer certification
    Given all required hike details are valid
    And the registration deadline is within the permitted two-week period before the hike
    And the selected NCC trail permits hiking during the selected season
    And the organizer's certification is expired or insufficient for the hike
    When the organizer submits the hike details
    Then the system rejects hike creation

  Scenario: Defer creation when NCC trail data cannot be validated
    Given an approved organizer has a certification valid on the hike date
    And the organizer's level is sufficient for the hike difficulty
    And all required hike details are valid
    And the registration deadline is within the permitted two-week period before the hike
    And the NCC trail data cannot be validated
    When the organizer submits the hike details
    Then the system does not create an unvalidated hike
    And the operation is rejected or deferred until validation is possible
