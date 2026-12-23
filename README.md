# Selenium Java E-Commerce Automation Framework

## Project Overview

A Java-based UI automation framework for testing
an e-commerce application using Selenium WebDriver
and TestNG.

## Technology Stack

- Java 17
- Selenium WebDriver
- Maven
- TestNG
- Page Object Model
- Log4j2
- Allure Reporting
- Git and GitHub
- GitHub Actions
- Docker
- Selenium Grid

## Framework Architecture

The framework follows Page Object Model and
Page Component Object patterns.

It includes:
- ThreadLocal WebDriver
- Browser Factory
- Reusable Wait Utilities
- External Configuration
- TestNG DataProviders
- Automatic Failure Screenshots
- Allure Reporting
- CI/CD Integration

## Test Scenarios

### Login
- Valid login
- Invalid login
- Empty username
- Empty password

### Inventory
- Product listing
- Product sorting

### Shopping Cart
- Add products
- Remove products
- Verify cart items

### Checkout
- Mandatory field validation
- Valid checkout details
- Complete order placement

## Execution

# Run all tests:
````bash
mvn clean test
````

# Run smoke tests:
````bash
mvn clean test -Dgroups=smoke
````

# Run with Firefox:
````bash
mvn clean test -Dbrowser=firefox
````

# Run headless:
````bash
mvn clean test -Dheadless=true
````

## Reports

# Generate Allure report:
````bash
allure generate target/allure-results --output target/allure-report
````

# Open Allure report:
````bash
allure open target/allure-report
````

## CI/CD

GitHub Actions automatically executes Selenium tests on pushes and pull requests.

## Reporting Artifacts
- TestNG results
- Allure HTML report
- Execution logs
- Failure screenshots
