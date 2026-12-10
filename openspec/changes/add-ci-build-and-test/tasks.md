# Tasks

## 1. Workflow

- [ ] 1.1 Add `.github/workflows/ci.yml` with triggers, JDK 21, Gradle setup, concurrency and `./gradlew build`; verify with `actionlint` or a green run on a PR.
- [ ] 1.2 Add failure-only upload of test reports; verify by a deliberately failing test on a throwaway branch producing the artifact.

## 2. Validation

- [ ] 2.1 Run the workflow on a PR and confirm TestContainers-based tests pass on GitHub runners.
- [ ] 2.2 Confirm Android/web client modules build on CI; otherwise exclude them or move them to a separate job and document it.
- [ ] 2.3 Confirm a second run shows Gradle cache hits and that a new push cancels the previous PR run.

## 3. Documentation

- [ ] 3.1 Add a CI note to `README.md`/`CLAUDE.md` (status badge, how to reproduce locally with `./gradlew build`); verify by review.
- [ ] 3.2 Optionally enable branch protection requiring the CI check on `main` (repository setting).
