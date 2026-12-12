# Test step

## Prerequisites

- `proposal.md` (created by `@claude plan`)
- at least one `specs/<capability>/spec.md` (created by `@claude design`)
- `design.md` (created by `@claude design`)
- `tasks.md` (created by `@claude design`) with every task ticked (ticked by `@claude build`)

## Procedure

1. **Verify**: follow `.claude/skills/openspec-verify-change/SKILL.md` and produce its verification report.
2. **Review**: review the code that implements the change (the files the verification report maps to
   the requirements, and their tests) for bugs, security problems, missing tests and deviations from the specs
   and `design.md`. Classify each finding as blocking or non-blocking.
3. **If the verification has CRITICAL issues or the review has blocking findings**: do not archive.
   Add a new task group `## <n>. Fixes from test` to `tasks.md` with one unchecked task per issue.
4. **Otherwise archive**: follow `.claude/skills/openspec-archive-change/SKILL.md`. Always sync the delta specs
   into `openspec/specs/` by following `.claude/skills/openspec-sync-specs/SKILL.md` directly, then move the change
   to `openspec/changes/archive/`.
5. In both cases, put the verification report and the review findings in the pull request body.

## Finish

- With findings: commit `docs: openspec test findings for <name>`; next command: `@claude build`
- Archived: commit `chore: archive <name> openspec change`; the pull request body uses `Closes #<issue number>`
  instead of `Refs`, so merging it closes the issue
