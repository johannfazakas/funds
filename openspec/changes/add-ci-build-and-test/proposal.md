## Why

There is no automated build or test run. Breakages on `main` or in pull requests are only discovered locally. The only workflow in the repository is `claude.yml`.

## What Changes

- Add a GitHub Actions workflow that builds the project and runs all tests on every push to `main` and on every pull request.
- Set up Java and Gradle with the `gradle/actions/setup-gradle` action, which caches Gradle dependencies between runs, so no hand-written cache configuration is needed.
- Build the Android client (`:client:android-client:assembleDebug`) and the web client (`:client:web-client` webpack build) as part of the same required check, together with the client SDK. This needs the Android SDK and Node available on the runner.
- Cancel superseded runs on the same pull request.
- When tests fail, keep the test reports on the workflow run itself: the Gradle HTML/XML test reports are uploaded with `actions/upload-artifact` and show up as downloadable artifacts at the bottom of the run's summary page (retained for a limited time, 90 days by default). No external storage or service is involved. The failing test names are also visible in the run log.

## Capabilities

### New Capabilities
- `ci-pipeline`: Automated build and test verification on `main` commits and pull requests.

### Modified Capabilities

## Impact

- New file `.github/workflows/ci.yml`. The Claude GitHub App cannot push files under `.github/workflows`, so the design will provide the file content as a sketch and the maintainer will add it.
- No application code changes.

## Decisions

- Android and web client builds are part of the required check (decided by the maintainer).
- Branch protection on `main` is included in the scope (decided by the maintainer). It is a repository setting, so the maintainer does it manually in GitHub, not in code. Add a branch protection rule or ruleset for `main` that requires the CI status check to pass before merging a pull request. Once the workflow has run once, its job name appears in the list of selectable checks. Optionally also require branches to be up to date before merging. Since this is a personal repository, keep admin bypass enabled so you are never locked out. The design and tasks will list this as a manual maintainer task, to be done after the first CI run.

- Branch protection on `main` requires the CI check to pass before merging. This is a repository setting, not code, so @johannfazakas sets it up in GitHub after the workflow has run once (its job name only appears in the list of selectable checks then):
  1. Settings → Branches (or Rules → Rulesets), add a rule for `main`.
  2. Enable "Require status checks to pass before merging" and select the CI job.
  3. Optionally enable "Require branches to be up to date before merging".
  4. Keep admin bypass enabled so a broken CI never locks the maintainer out.
- The maintainer (@johannfazakas) adds `.github/workflows/ci.yml` from the sketch in the design.

## Open questions

None.

Issue: #2
