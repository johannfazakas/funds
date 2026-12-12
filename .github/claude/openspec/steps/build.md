# Build step

## Prerequisites

- `proposal.md` (created by `@claude plan`)
- at least one `specs/<capability>/spec.md` (created by `@claude design`)
- `design.md` (created by `@claude design`)
- `tasks.md` (created by `@claude design`)

If `tasks.md` has no unchecked tasks, reply that the build is done, give the next command, and stop.

## Procedure

1. Check that the tasks already ticked are really present in the code, and untick any that are not.
2. Take the task group given in the command, otherwise the first group with unchecked tasks.
3. Follow `.claude/skills/openspec-apply-change/SKILL.md` for that group only, ticking each task as you finish it.
4. Run the relevant build and tests if the environment allows it, and say in the pull request whether you could.

## Finish

- Commit: `feat: <task group title> (<name>)`
- Next command: `@claude build` while unchecked tasks remain, otherwise `@claude test`
