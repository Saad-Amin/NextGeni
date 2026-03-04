Feature: Authentication and Agency APIs

  Scenario: Case1 - Invalid Login
    When User sends POST request to Login with invalid credentials
    Then Response message should be "Invalid credentials"

  Scenario: Case2 - Create Agency Without Authentication
    When User sends POST request to Create without token
    Then Response message should be "Please authenticate"

  Scenario: Case3 - Login, Create Agency and Get By Id
    Given User logs in with valid admin credentials
    When User creates agency with Bearer token
    And User fetches agency by stored id
    Then Agency details should match the created values