@mobile @products
Feature: Mobile Product Catalogue
  As a logged-in mobile user
  I want to browse products and manage my cart
  So that I can purchase items

  Background:
    Given the user is logged in on the mobile app

  @smoke @regression
  Scenario: Products screen shows all products
    Then the products screen should show at least 6 products

  @smoke @regression
  Scenario: Add single product to cart
    When the user adds the first product to cart
    Then the cart badge count should be 1

  @regression
  Scenario: Add multiple products to cart
    When the user adds 3 products to the cart
    Then the cart badge count should be 3

  @smoke @regression
  Scenario: View cart after adding product
    When the user adds the first product to cart
    And the user opens the mobile cart
    Then the mobile cart should contain 1 items
    And the mobile cart should not be empty

  @regression
  Scenario: Scroll down on products screen
    When the user scrolls down on the products screen
    Then the products screen should show at least 4 products

  @regression
  Scenario: Sort products by name ascending
    When the user sorts mobile products by name
    Then the products screen should show at least 4 products
