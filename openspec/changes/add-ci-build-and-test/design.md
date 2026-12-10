# Design

## Context

Gradle multi-module Kotlin project; services target JRE 21, KMP client modules target Java 17 bytecode. Integration tests use TestContainers, which works on GitHub-hosted `ubuntu-latest` runners (Docker preinstalled). Client modules include Android and Kotlin/JS (npm/webpack) targets.

## Goals / Non-Goals

**Goals:**
- Fast, reliable `build` + `test` on `main` and PRs.

**Non-Goals:**
- Deployment, publishing Docker images, release automation.
- Running the Android emulator or UI tests.

## Decisions

- **Single workflow `.github/workflows/ci.yml`**, triggers `push: branches: [main]` and `pull_request`. Simple; split into jobs later if needed.
- **JDK 21 (Temurin)** via `actions/setup-java`, which also covers the Java 17 targets.
- **`gradle/actions/setup-gradle`** for caching and wrapper validation, over hand-rolled `actions/cache`.
- **Command: `./gradlew build`** (includes `test`). Alternative: start with backend-only (`./gradlew build -x :client:android-client:build`) if Android SDK setup proves heavy; Android SDK is preinstalled on ubuntu runners, so full build is tried first.
- **Concurrency group** per workflow+ref with `cancel-in-progress` for PRs.
- **Upload `**/build/reports/tests` and `**/build/test-results`** on failure via `actions/upload-artifact`.
- **Permissions**: `contents: read` only.

Sketch:

```yaml
name: CI
on:
  push: { branches: [main] }
  pull_request:
concurrency:
  group: ci-${{ github.workflow }}-${{ github.ref }}
  cancel-in-progress: ${{ github.event_name == 'pull_request' }}
permissions: { contents: read }
jobs:
  build:
    runs-on: ubuntu-latest
    timeout-minutes: 30
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { distribution: temurin, java-version: 21 }
      - uses: gradle/actions/setup-gradle@v4
      - run: ./gradlew build
      - if: failure()
        uses: actions/upload-artifact@v4
        with:
          name: test-reports
          path: |
            **/build/reports/tests
            **/build/test-results
```

## Risks / Trade-offs

- [Claude app cannot create workflow files] → maintainer adds the file manually.
- [Kotlin/JS/npm and Android parts may fail or be slow on CI] → fall back to backend-only build, or separate job.
- [TestContainers flakiness / slow Kafka startup] → timeout and, if needed, retries.
- [Free runner minutes on private repo] → caching and cancellation limit usage.

## Open Questions

- Should the Android/web client builds be part of the required check, or a separate non-blocking job?
- Should branch protection require this check on `main`?
