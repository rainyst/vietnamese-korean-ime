# Development governance

This project adopts the shared core development policy below. Lower-level project rules and task decisions cannot weaken it.

## Adopted core policy

- Policy revision: 1
- Source commit: c0e7174d1a010140377ba146cf537dd408b76955
- Local copy: `governance/core-principles.md`

## Authority and product rules

- Apply the order `core principles > project boundaries and accepted ADRs > task contract`.
- If rules conflict or a project boundary must change, stop and ask the user; record approved structural decisions in `docs/adr/`.
- Keep product purpose and durable product principles in `docs/product-constitution.md` only when useful. Product requirements do not override development governance.

## Project kickoff and task intake

- For an existing project, inspect instructions, manifests, code, docs, tests, and available check commands before asking the user for discoverable details.
- For a greenfield project, begin from the user's free-form problem and outcome; propose technical defaults and ask only about unknowns that change outcome, scope, or risk.
- Identify stack-specific run/test/lint/build commands and one observable acceptance check. Mark unavailable checks as not run.
- For medium or multi-step work, draft `governance/feature-brief-template.md` from repository evidence. Distinguish user-stated constraints from evidence-backed constraints; do not invent prohibitions.
- Work in small verified slices. Preserve unrelated user changes.

## Subagent coordination

- Delegate bounded tasks with goal, context, owned scope, acceptance criteria, and verification commands.
- Do not assign overlapping files or shared contracts to parallel implementation agents; split or serialize those tasks.
- The coordinator reviews and integrates each diff and runs the agreed integration checks. Agent reports are not completion evidence by themselves.
- Delegation does not bypass risk classification or user-approval gates.

## Project-local working memory

- Create `memory/WORKING_STATE.md` only when multi-step, parallel, or handoff work benefits from it. Keep it local and concise.
- The coordinating agent is the sole writer; verify snapshot facts against Git, PRs, and project documents.
- Never store credentials, secrets, personal data, or raw conversation logs in working memory.

## Risk, approval, and verification

- Uncertain risk is not low risk. Before elevated, high, or unclear-risk changes, report impact, alternatives, recovery, and checks; wait for explicit user approval before editing and again before push.
- Low-risk changes may use the project's PR workflow only when acceptance criteria and applicable checks pass. Do not assume CI or branch protection exists; inspect the actual repository settings and check results.
- Deployment, production data/schema changes, credentials/permissions, destructive operations, and external infrastructure changes require separate informed approval.
- Add a focused regression check for non-trivial behavior. Report changed files, checks run/not run, residual risks, and outstanding approvals.
- On failure, restore only the current attempt and verify restoration; do not overwrite unrelated work.

## ADR template

Use `docs/adr/TEMPLATE.md` for approved changes to architecture, project boundaries, shared contracts, or long-term compatibility.
