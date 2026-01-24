Feature: Async API Endpoints Testing
  As a client of the async API
  I want to test various async endpoints
  So that I can verify the functionality works correctly

  Background:
    Given the application is running
    And the async endpoints are available

  Scenario: Basic async endpoint success
    When I make a GET request to "/api/async/basic"
    Then the response status should be 200
    And the response should contain "Async processing finished"

  Scenario: Health endpoint success
    When I make a GET request to "/api/async/health"
    Then the response status should be 200
    And the response should be "Async controller is healthy"

  Scenario: Annotation async endpoint success
    When I make a GET request to "/api/async/annotation"
    Then the response status should be 200
    And the response should contain "@Async processing finished"

  Scenario: Aggregation endpoint success
    When I make a GET request to "/api/async/aggregation"
    Then the response status should be 200
    And the response should contain "exchangeRateResponse"
    And the response should contain "headerResponse"
    And the response should contain "user"

  Scenario: Basic async endpoint timeout handling
    When I make a GET request to "/api/async/basic" with timeout of "100ms"
    Then the response should handle timeout gracefully
    And the response should not be empty

  Scenario: Invalid endpoint returns 404
    When I make a GET request to "/api/async/invalid"
    Then the response status should be 404

  Scenario: Concurrent requests to basic async endpoint
    When I make 5 concurrent GET requests to "/api/async/basic"
    Then all responses should have status 200
    And all responses should contain "Async processing finished"
    And responses should be received within reasonable time
