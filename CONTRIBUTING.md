# Contributing to ProjectCar

Use JDK 17 and the Maven wrapper from the repository root. Use a full Git clone
so Spotless can compare Java files with the shared baseline `0835ae1`.
For a shallow checkout, run `git fetch --unshallow` first.

## Before opening a pull request

1. For routine changes, branch from `develop` and target `develop` in the PR. Use a short topic name such as
   `feature/booking-reassignment`, `fix/booking-status` or `chore/build-checks`.
2. Add a regression test for each bug fix. Cover success and rejection paths,
   including persisted state and notifications where relevant.
3. Run `sh mvnw spotless:apply` and review the diff. Spotless formats entire Java
   files changed since the baseline using Google Java Format with AOSP style.
4. Run `sh mvnw clean verify`. On Windows use `mvnw.cmd` in place of `sh mvnw`.
5. Use Conventional Commits such as `fix(booking): reject overlapping jobs`.
   Describe behavior changes, migration needs and test results in the PR.
   Request review from a teammate before merging.

## Java conventions

- Use four spaces, PascalCase types, lowerCamelCase members and UPPER_SNAKE_CASE constants.
  Keep new package segments lowercase under the existing application root.
- Keep HTTP validation in controllers and business rules in services.
  Use constructor injection. Put transaction boundaries around business operations.
- Keep queries free of writes and notifications. Preserve API and database values
  when refactoring status types. Use DTOs at the HTTP boundary.
- Catch specific exceptions and log useful context without credentials or tokens.
  Checkstyle scans production and test sources for empty statements, equals/hashCode
  consistency and catches of Error or Throwable.

## Tests and coverage

Run a focused test with `sh mvnw -Dtest=BookingAssignmentServiceTest test`.
The default suite runs without database credentials. The Spring context smoke
test runs only when DB_URL is supplied. Use an isolated test database for it.

Open `target/site/jacoco/index.html` after verification. Review missed branches and
aim for 80% line coverage on new business logic. This is a review target. The
build reports coverage without enforcing a repository-wide minimum.

The Java quality workflow runs on pull requests and pushes to main and develop.
Download the java-reports artifact for test, coverage and Checkstyle results.
Deployment workflows run independently.
