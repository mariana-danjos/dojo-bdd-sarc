# language: en
Feature: Resource Allocation
  As an IT Academy collaborator
  I want to be able to reserve notebooks, rooms, and labs
  So that students can learn

  Background:
    Given that resources and collaborators are registered in the system

  Scenario: Successful allocation of an available resource
    Given a collaborator wants to allocate an available notebook
    When they request the reservation for a given day
    Then the system should successfully confirm the allocation

  # Rule 1 - A resource cannot have more than one allocation on the same day
  Scenario: Attempt to allocate a resource that is already reserved
    Given a notebook is already reserved for a given day
    And another collaborator wants to allocate the same notebook
    When they request the reservation for that same day
    Then the system should reject the allocation with a business rule error

  # Rule 2 - A lab cannot be combined with any other resource on the same day
  Scenario: A collaborator tries to allocate a lab and a notebook on the same day
    Given a collaborator already reserved a lab for a given day
    And they also want to allocate a notebook
    When they request the reservation for that same day
    Then the system should reject the allocation with a business rule error

  Scenario: A collaborator tries to allocate a notebook and a lab on the same day
    Given a collaborator already reserved a notebook for a given day
    And they also want to allocate a lab
    When they request the reservation for that same day
    Then the system should reject the allocation with a business rule error

  Scenario: A collaborator tries to allocate a lab and a room on the same day
    Given a collaborator already reserved a lab for a given day
    And they also want to allocate a room
    When they request the reservation for that same day
    Then the system should reject the allocation with a business rule error

  # Rule 3 - Notebook + room is the only allowed double combination
  Scenario: A collaborator allocates a notebook and a room on the same day
    Given a collaborator already reserved a notebook for a given day
    And they also want to allocate a room
    When they request the reservation for that same day
    Then the system should successfully confirm the allocation