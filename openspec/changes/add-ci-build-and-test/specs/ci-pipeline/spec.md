# Spec Delta

## Purpose
Defines the automated continuous integration behavior that verifies the project builds and its tests pass for every change proposed or merged.

## ADDED Requirements

### Requirement: CI runs on main and pull requests
The CI pipeline SHALL run automatically on every push to `main` and on every pull request targeting `main`.

#### Scenario: Commit pushed to main
- **WHEN** a commit is pushed to `main`
- **THEN** the build and test pipeline runs for that commit

#### Scenario: Pull request opened or updated
- **WHEN** a pull request is opened, reopened, or receives new commits
- **THEN** the build and test pipeline runs and reports its status on the pull request

### Requirement: CI builds and tests the backend
The pipeline SHALL build all backend modules and run all their tests, including tests that require containers (PostgreSQL, Kafka via TestContainers).

#### Scenario: All tests pass
- **WHEN** the build compiles and every test passes
- **THEN** the pipeline reports success

#### Scenario: Compilation or test failure
- **WHEN** the build fails to compile or any test fails
- **THEN** the pipeline reports failure and makes test reports available for download

### Requirement: CI avoids redundant work
The pipeline SHALL cancel in-progress runs superseded by a newer commit on the same pull request, and SHALL reuse cached Gradle dependencies between runs.

#### Scenario: New commit pushed to an open PR
- **WHEN** a new commit is pushed while a run for the same PR is in progress
- **THEN** the older run is cancelled
