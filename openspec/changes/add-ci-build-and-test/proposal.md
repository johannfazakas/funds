## Why

There is no automated build or test run. Breakages on `main` or in pull requests are only discovered locally. The only workflow in the repository is `claude.yml`.

## What Changes

- Add a GitHub Actions workflow that builds the project and runs all tests on every push to `main` and on every pull request.
- Set up Java and Gradle with the `gradle/actions/setup-gradle` action, which caches Gradle dependencies between runs, so no hand-written cache configuration is needed.
- Cancel superseded runs on the same pull request.
- When tests fail, keep the test reports on the workflow run itself: the Gradle HTML/XML test reports are uploaded with `actions/upload-artifact` and show up as downloadable artifacts at the bottom of the run's summary page (retained for a limited time, 90 days by default). No external storage or service is involved. The failing test names are also visible in the run log.

## Capabilities

### New Capabilities
- `ci-pipeline`: Automated build and test verification on `main` commits and pull requests.

### Modified Capabilities

## Impact

- New file `.github/workflows/ci.yml`. The Claude GitHub App cannot push files under `.github/workflows`, so a maintainer must add it; the content will be provided in the design.
- No application code changes.

## Open questions

- Should the Android/web client builds be part of the required check or a separate non-blocking job? (Decided in design.)
- Should branch protection require the CI check on `main`? (Repository setting, to be done by a maintainer.)

Issue: #2
