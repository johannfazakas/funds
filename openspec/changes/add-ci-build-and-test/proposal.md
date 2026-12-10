# Proposal

## Why

There is no automated build or test run. Breakages on `main` or in pull requests are only discovered locally. The repository only has Claude-related workflows (`claude.yml`, `claude-code-review.yml`).

## What Changes

- Add a GitHub Actions workflow that builds the project and runs all tests on every push to `main` and on every pull request.
- Cache Gradle dependencies and wrapper to keep runs fast.
- Upload test reports as artifacts when the run fails.
- Cancel superseded runs on the same PR/branch.

## Capabilities

### New Capabilities
- `ci-pipeline`: Automated build and test verification on `main` commits and pull requests.

### Modified Capabilities

## Impact

- New file `.github/workflows/ci.yml` (note: the Claude GitHub App cannot push workflow files, so the file must be added by a maintainer, e.g. copied from the design).
- No application code changes.
- Optional follow-up: configure branch protection to require the CI check.
