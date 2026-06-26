# language: en
Feature: Resource Allocation
  As an IT Academy collaborator
  I want to be able to reserve notebooks, rooms, and labs
  So that students can learn

  Background:
    Given that resources and collaborators are registered in the system

  Scenario: Successful allocation of an available resource
    Given that the collaborator "10002020" wants to allocate the notebook "CEPES1983"
    When they request the reservation for the date "2026-06-12"
    Then the system should successfully confirm the allocation

  # Rule 1 - A resource cannot have more than one allocation on the same day
  Scenario: Attempt to allocate a resource that is already reserved
    Given that the collaborator "10002020" has already reserved the notebook "CEPES1983" for "2026-07-01"
    And the collaborator "20002026" wants to allocate the same notebook
    When they request the reservation for the date "2026-07-01"
    Then the system should reject it with a business rule error

  # Rule 2 - A lab cannot be combined with any other resource on the same day
  Scenario: Collaborator tries to allocate a lab and a notebook on the same day
    Given that the collaborator "10002020" has already reserved the lab "411" for "2026-07-10"
    And they also want to allocate the notebook "CEPES1983"
    When they request the reservation for the date "2026-07-10"
    Then the system should reject it with a business rule error

  Scenario: Collaborator tries to allocate a notebook and a lab on the same day
    Given that the collaborator "20002024" has already reserved the notebook "CEPES1995" for "2026-07-15"
    And they also want to allocate the lab "312"
    When they request the reservation for the date "2026-07-15"
    Then the system should reject it with a business rule error

  Scenario: Collaborator tries to allocate a lab and a room on the same day
    Given that the collaborator "20002026" has already reserved the lab "LAPRO" for "2026-07-20"
    And they also want to allocate the room "512"
    When they request the reservation for the date "2026-07-20"
    Then the system should reject it with a business rule error

  # Rule 3 - Notebook + room is the only allowed double combination
  Scenario: Allocation of a notebook and a room on the same day
    Given that the collaborator "10002020" has already reserved the notebook "CEPES1983" for "2026-09-01"
    And they also want to allocate the room "512"
    When they request the reservation for the date "2026-09-01"
    Then the system should successfully confirm the allocation