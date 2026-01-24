# 🥒 Cucumber BDD Test Suite

## 📋 **Overview**

This document describes the comprehensive Cucumber Behavior-Driven Development (BDD) test suite for the Spring Boot Async application. The test suite provides end-to-end testing with readable, business-friendly scenarios.

---

## 🚀 **Features Covered**

### **1. Async Endpoints Testing** (`async-endpoints.feature`)
- ✅ **Basic Async Endpoint** - Success scenarios
- ✅ **Health Endpoint** - Health check functionality
- ✅ **Annotation Async Endpoint** - @Async method testing
- ✅ **Aggregation Endpoint** - Complex data aggregation
- ✅ **Timeout Handling** - Graceful timeout management
- ✅ **Error Scenarios** - Invalid endpoints and 404 handling
- ✅ **Concurrent Requests** - Multiple simultaneous requests

### **2. Error Handling Testing** (`error-handling.feature`)
- ✅ **Service Unavailability** - Graceful degradation
- ✅ **Circuit Breaker** - Fault tolerance patterns
- ✅ **Retry Mechanisms** - Automatic retry logic
- ✅ **Error Details Control** - Detailed vs generic error messages
- ✅ **Load Testing** - High concurrency error handling

### **3. Performance Testing** (`performance.feature`)
- ✅ **Response Time Measurement** - SLA verification
- ✅ **Load Testing** - Gradual load increase
- ✅ **Stress Testing** - High concurrency scenarios
- ✅ **Memory Usage** - Resource consumption monitoring
- ✅ **Resource Cleanup** - Thread and memory leak detection

---

## 🏗️ **Test Architecture**

### **Step Definitions Classes**

#### **AsyncEndpointsStepDefinitions.java**
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ContextConfiguration
public class AsyncEndpointsStepDefinitions {
    // Handles basic endpoint testing, concurrent requests, and response validation
}
```

#### **ErrorHandlingStepDefinitions.java**
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ContextConfiguration
public class ErrorHandlingStepDefinitions {
    // Handles error scenarios, circuit breaker testing, and retry mechanisms
}
```

#### **PerformanceStepDefinitions.java**
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ContextConfiguration
public class PerformanceStepDefinitions {
    // Handles performance testing, memory monitoring, and resource cleanup
}
```

---

## 🎯 **Running Cucumber Tests**

### **Run All Cucumber Tests**
```bash
mvn test -Dtest=CucumberTestRunner
```

### **Run Specific Feature**
```bash
mvn test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@async-endpoints"
mvn test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@error-handling"
mvn test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@performance"
```

### **Run with Specific Tags**
```bash
mvn test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@smoke"
mvn test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@regression"
```

---

## 📊 **Test Reports**

### **Generated Reports**
- **HTML Report**: `target/cucumber-reports.html`
- **JSON Report**: `target/cucumber-reports.json`
- **JUnit XML**: `target/cucumber-junit.xml`

### **Report Features**
- ✅ **Interactive HTML** - Clickable scenarios and steps
- ✅ **Screenshots** - Visual evidence (when applicable)
- ✅ **Timing Information** - Response time metrics
- ✅ **Error Details** - Stack traces and failure analysis
- ✅ **Coverage Metrics** - Feature and scenario coverage

---

## 🔧 **Configuration**

### **Maven Dependencies**
```xml
<!-- Cucumber BDD Testing Dependencies -->
<dependency>
    <groupId>io.cucumber</groupId>
    <artifactId>cucumber-java</artifactId>
    <version>7.15.0</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>io.cucumber</groupId>
    <artifactId>cucumber-spring</artifactId>
    <version>7.15.0</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>io.cucumber</groupId>
    <artifactId>cucumber-junit-platform-engine</artifactId>
    <version>7.15.0</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>io.rest-assured</groupId>
    <artifactId>rest-assured</artifactId>
    <version>5.4.0</version>
    <scope>test</scope>
</dependency>
```

### **Cucumber Configuration** (`cucumber.properties`)
```properties
cucumber.glue=com.kalli.tek.async.cucumber
cucumber.features=classpath:features
cucumber.plugin=pretty,html:target/cucumber-reports.html,json:target/cucumber-reports.json
cucumber.filter.tags=not @ignore
cucumber.object-factory=io.cucumber.spring.SpringFactory
cucumber.strict=true
```

---

## 📝 **Example Scenarios**

### **Basic Async Endpoint Test**
```gherkin
Scenario: Basic async endpoint success
  When I make a GET request to "/api/async/basic"
  Then the response status should be 200
  And the response should contain "Async processing finished"
```

### **Concurrent Load Test**
```gherkin
Scenario: Concurrent requests to basic async endpoint
  When I make 5 concurrent GET requests to "/api/async/basic"
  Then all responses should have status 200
  And all responses should contain "Async processing finished"
  And responses should be received within reasonable time
```

### **Performance SLA Test**
```gherkin
Scenario: Response time measurement for basic endpoint
  When I make a GET request to "/api/async/basic"
  Then the response should be received within "5" seconds
  And the response status should be 200
```

---

## 🔍 **Test Data Management**

### **Dynamic Test Data**
- ✅ **Random Ports** - Each test runs on random port
- ✅ **Concurrent Execution** - Multiple requests simultaneously
- ✅ **Realistic Payloads** - Production-like data structures
- ✅ **Edge Cases** - Timeout, error, and failure scenarios

### **Test Isolation**
- ✅ **Spring Context** - Fresh context for each test suite
- ✅ **Database Cleanup** - Clean state between tests
- ✅ **Resource Management** - Proper cleanup of threads and connections

---

## 📈 **Performance Metrics**

### **Monitored Metrics**
- ✅ **Response Times** - Individual and average response times
- ✅ **Success Rates** - Percentage of successful requests
- ✅ **Throughput** - Requests per second
- ✅ **Memory Usage** - Heap memory consumption
- ✅ **Thread Count** - Active thread monitoring
- ✅ **Resource Cleanup** - Memory leak detection

### **Performance Benchmarks**
- **Basic Endpoint**: < 5 seconds response time
- **Aggregation Endpoint**: < 15 seconds response time
- **Annotation Endpoint**: < 5 seconds response time
- **Concurrent Load**: > 95% success rate under load
- **Stress Testing**: > 90% success rate at high concurrency

---

## 🚨 **Error Handling**

### **Tested Error Scenarios**
- ✅ **Service Unavailability** - Graceful degradation
- ✅ **Timeout Scenarios** - Proper timeout handling
- ✅ **Circuit Breaker** - Fault tolerance activation
- ✅ **Retry Logic** - Automatic retry mechanisms
- ✅ **Invalid Requests** - 404 and validation errors
- ✅ **Resource Exhaustion** - Memory and thread limits

### **Error Response Validation**
- ✅ **Status Codes** - Correct HTTP status codes
- ✅ **Error Messages** - Appropriate error descriptions
- ✅ **Security** - No sensitive information leakage
- ✅ **Consistency** - Uniform error response format

---

## 🔄 **CI/CD Integration**

### **Maven Integration**
```bash
# Run Cucumber tests in CI/CD pipeline
mvn clean test -Dtest=CucumberTestRunner

# Generate reports for pipeline artifacts
mvn test -Dtest=CucumberTestRunner -Dcucumber.plugin="json:target/cucumber-reports.json"
```

### **Jenkins Pipeline Example**
```groovy
stage('BDD Tests') {
    steps {
        sh 'mvn test -Dtest=CucumberTestRunner'
        publishHTML([
            allowMissing: false,
            alwaysLinkToLastBuild: true,
            keepAll: true,
            reportDir: 'target',
            reportFiles: 'cucumber-reports.html',
            reportName: 'Cucumber BDD Report'
        ])
    }
}
```

---

## 🎯 **Best Practices**

### **Scenario Design**
- ✅ **Business Language** - Readable by non-technical stakeholders
- ✅ **Independent Scenarios** - No dependencies between tests
- ✅ **Comprehensive Coverage** - Happy path and edge cases
- ✅ **Reusable Steps** - DRY principle in step definitions

### **Test Maintenance**
- ✅ **Modular Structure** - Organized by feature area
- ✅ **Clear Naming** - Descriptive scenario and step names
- ✅ **Documentation** - Inline comments and external docs
- ✅ **Version Control** - Track test evolution

---

## 🚀 **Advanced Features**

### **Custom Hooks**
- ✅ **Before/After Hooks** - Setup and teardown logic
- ✅ **Conditional Execution** - Environment-specific tests
- ✅ **Data Seeding** - Test data preparation
- ✅ **Cleanup Operations** - Resource management

### **Integration Points**
- ✅ **External APIs** - Real service integration testing
- ✅ **Database Testing** - Data persistence validation
- ✅ **Message Queues** - Async message testing
- ✅ **Caching** - Cache behavior verification

---

## 🎉 **Benefits**

### **Business Value**
- ✅ **Stakeholder Communication** - Shared understanding of requirements
- ✅ **Living Documentation** - Always up-to-date specifications
- ✅ **Risk Reduction** - Early detection of issues
- ✅ **Quality Assurance** - Comprehensive test coverage

### **Technical Benefits**
- ✅ **End-to-End Testing** - Full application flow validation
- ✅ **Regression Prevention** - Automated safety net
- ✅ **Performance Monitoring** - Continuous performance tracking
- ✅ **Maintainability** - Easy to understand and modify

---

## 📞 **Support and Troubleshooting**

### **Common Issues**
- **Port Conflicts** - Tests use random ports to avoid conflicts
- **Timing Issues** - Appropriate timeouts for async operations
- **Resource Leaks** - Proper cleanup in test teardown
- **Environment Dependencies** - Isolated test environments

### **Debugging Tips**
- ✅ **Verbose Logging** - Enable detailed logging for debugging
- ✅ **Step-by-Step Execution** - Run scenarios individually
- ✅ **Report Analysis** - Use HTML reports for detailed failure analysis
- ✅ **Test Data Inspection** - Verify test data and state

---

**🥒 Your Spring Boot Async application now has a comprehensive Cucumber BDD test suite covering all major functionality!**
