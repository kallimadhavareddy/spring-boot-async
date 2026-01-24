Feature: Async Error Handling
  As a client of the async API
  I want to test error handling scenarios
  So that I can verify the application handles failures gracefully

  Background:
    Given the application is running
    And the async endpoints are available

  Scenario: Service unavailable scenario
    When the async service is unavailable
    And I make a GET request to "/api/async/basic"
    Then the response should handle service unavailability gracefully
    And the response status should indicate server error

  Scenario: Circuit breaker activation
    When multiple failures occur for the aggregation endpoint
    And I make a GET request to "/api/async/aggregation"
    Then the circuit breaker should be activated
    And the response should indicate service is temporarily unavailable

  Scenario: Retry mechanism testing
    When the external service is temporarily failing
    And I make a GET request to "/api/async/aggregation"
    Then the system should retry the request
    And eventually succeed or fail gracefully

  Scenario: Timeout with error details enabled
    Given error details are enabled
    When I make a request that times out
    Then the response should contain detailed error information
    And the response should include timeout duration

  Scenario: Timeout with error details disabled
    Given error details are disabled
    When I make a request that times out
    Then the response should contain generic error message
    And the response should not include sensitive information

  Scenario: Concurrent load testing
    When I make 20 concurrent requests to "/api/async/aggregation"
    Then the system should handle the load without crashing
    And most requests should succeed
    And response times should be reasonable
