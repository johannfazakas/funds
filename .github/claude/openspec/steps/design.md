# Design step

## Prerequisites

- `proposal.md` (created by `@claude plan`)

If `design.md` and `tasks.md` already exist, reply that the design is done, give the next command, and stop.

## Procedure

1. Follow `.claude/skills/openspec-continue-change/SKILL.md` repeatedly, one artifact at a time in the order
   given by `openspec status --change <name> --json`, until every artifact exists:
   specs, then `design.md`, then `tasks.md`.
2. Group `tasks.md` into numbered task groups (`## 1. ...`), each small enough for one reviewable pull request.
3. Run `openspec validate <name>` and fix the problems it reports.
4. Do not implement any code.

## Finish

- Commit: `docs: openspec design for <name>`
- Next command: `@claude build`
