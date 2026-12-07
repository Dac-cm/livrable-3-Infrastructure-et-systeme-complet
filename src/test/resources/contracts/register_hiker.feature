Feature: Register a hiker
  As a club member
  I want to register as a hiker
  So that I can use CAR-HMS

  Scenario: A member registers with a valid invitation code
    Given a club member has a valid invitation code
    And the email address is not already associated with an account
    And the member accepts the liability waiver
    When the member submits valid required hiker details
    Then the system creates an active hiker account
    And the account has a unique email address

  Scenario: Registration is rejected with an invalid invitation code
    Given a club member has an invalid invitation code
    When the member submits the registration form
    Then the system rejects the registration
    And no hiker account is created

  Scenario: Registration is rejected when the email already exists
    Given an account already uses the submitted email address
    When a club member submits the registration form
    Then the existing account remains unchanged

  Scenario: A minor registers with guardian acceptance
    Given a club member is under 18 years old
    And the member has a valid invitation code
    When the member submits valid details and guardian acceptance
    Then the system records the guardian's name
