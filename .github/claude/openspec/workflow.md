# OpenSpec workflow

Changes live in `openspec/changes/<name>/`. Their progress is derived from the files in that folder.

## Commands

The word right after `@claude` selects the step. Anything after it is extra guidance for that step.

| Command | Step file |
|---|---|
| `@claude plan` | `.github/claude/openspec/steps/plan.md` |
| `@claude design` | `.github/claude/openspec/steps/design.md` |
| `@claude build [group]` | `.github/claude/openspec/steps/build.md` |
| `@claude test` | `.github/claude/openspec/steps/test.md` |

When a command is given, read only its step file and follow it. Do not read the other step files.

`@claude` without a command runs no OpenSpec step: on an issue, answer or do what is asked;
on a pull request of a change, apply the feedback to the files of that pull request.

## Where a step runs

- **On an issue**, a step starts from `main` on a new branch and opens a new pull request.
- **On a pull request** of a change, a step commits to that pull request's branch.

## Find the change

- On a pull request: the folder under `openspec/changes/` that the pull request adds or modifies.
- On an issue: the change named in the comment, otherwise the change whose `proposal.md`
  contains `Issue: #<issue number>`.
- If no change or more than one matches (except for `plan`, which creates one), say so in your comment and stop.

## Prerequisites

Every step file starts with the files that must already exist in `openspec/changes/<name>/`.
Check each of them before doing anything else. If one is missing or empty, do not change anything:
reply that the step cannot run, list the missing files, name the command that creates them, and stop.

## Rules for every step

- Nobody can answer you during the run, so ask questions on GitHub instead of in the session.
  When a skill tells you to ask the user something, follow the rules below instead.
- For minor or easily reversible choices, decide yourself and record the decision as an open question
  in the file you write and in the pull request body.
- When you really do not know how to proceed, or a choice is important and costly to undo
  (scope, data model, public API, security, removing behaviour), stop and ask instead of guessing:
  - List the questions in your comment, each with the options you see and the one you recommend.
  - Do not commit anything that depends on the answers. Work that does not depend on them may still be committed.
  - Say how to continue: repeat the same command with the answers, for example `@claude design use option B`.
- Commit with the message given in the step file and push.
- On an issue, open the pull request yourself with `gh pr create` against `main` instead of only giving a link.
  Title: `OpenSpec <step>: <name>`. Body: a short summary, the open questions, the next command,
  and the line `Refs #<issue number>` unless the step file says otherwise.
- Finish by updating your comment with what you did, the progress (for example `3/4 artifacts` or `5/12 tasks`),
  the pull request link, and the next command.
- Never edit files under `.github/workflows`. If a task needs that, put the proposed file content
  in your comment and leave the task unticked.
