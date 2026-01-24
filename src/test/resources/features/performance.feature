Feature: Async Performance Testing
  As a system administrator
  I want to test the performance characteristics of async endpoints
  So that I can ensure the application meets performance requirements

  Background:
    Given the application is running
    And the async endpoints are available

  Scenario: Response time measurement for basic endpoint
    When I make a GET request to "/api/async/basic"
    Then the response should be received within "5" seconds
    And the response status should be 200

  Scenario: Response time measurement for aggregation endpoint
    When I make a GET request to "/api/async/aggregation"
    Then the response should be received within "15" seconds
    And the response status should be 200

  Scenario: Response time measurement for annotation endpoint
    When I make a GET request to "/api/async/annotation"
    Then the response should be received within "5" seconds
    And the response status should be 200

  Scenario: Load testing with gradual increase
    When I gradually increase concurrent requests from 1 to 10
    And each request goes to "/api/async/basic"
    Then the average response time should remain under "3" seconds
    And the success rate should be above "95" percent

  Scenario: Stress testing with high concurrency
    When I make 50 concurrent requests to "/api/async/basic"
    Then the system should not crash
    And at least "90" percent of requests should succeed
    And the average response time should be under "10" seconds

  Scenario: Memory usage during async processing
    When I make 20 concurrent requests to "/api/async/aggregation"
    Then memory usage should remain stable
    And no memory leaks should occur

  Scenario: Resource cleanup after timeout
    When I make requests that timeout
    Then system resources should be properly cleaned up
    And no thread leaks should occur
