# Plan step

## Prerequisites

- No change under `openspec/changes/` has a `proposal.md` containing `Issue: #<issue number>`.
  If one exists, reply with its name and the next command for it, and stop.

## Procedure

1. Read the issue title, body and the triggering comment.
2. Run `openspec new change <kebab-case-name>`, then use `openspec instructions proposal --change <name> --json`
   to write only `proposal.md`. End it with the line `Issue: #<issue number>`.
3. Do not write specs, design or tasks, and do not implement any code.

## Finish

- Commit: `docs: openspec proposal for <name>`
- Next command: `@claude design`
