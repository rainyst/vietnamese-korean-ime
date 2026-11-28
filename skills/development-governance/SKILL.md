---
name: development-governance
description: "Plan and verify safe LLM-assisted code changes."
version: 1.0.0
author: Project maintainers
license: MIT
platforms: [linux, macos, windows]
metadata:
  hermes:
    tags: [Development, Planning, Verification, Risk]
    related_skills: []
---

# Development Governance

Use this workflow for repositories that adopt `governance/core-principles.md`. Follow `AGENTS.md` for project boundaries and the risk/PR gates.

## When to Use

- Planning and executing code changes in a governed repository.
- Not as authorization for deployment or other operational actions.

## Procedure

1. Inspect project instructions, core principles, product constitution when present, ADRs, worktree, relevant files, and callers. Treat local working memory as an unverified snapshot.
2. Agree on observable acceptance criteria, assumptions, non-goals, and applicable product-principle IDs; state when none apply.
3. For medium or multi-step work, draft a feature brief from user intent and repository evidence. Keep it in the plan/PR unless durable traceability warrants a separate file.
4. Assess risk and recovery before editing. Unclear risk is not low risk; present structural changes for approval and record accepted boundary changes in an ADR.
5. Delegate only bounded tasks. Avoid overlapping files/contracts; the coordinator reviews and integrates diffs and reruns agreed integration checks.
6. Make the smallest useful change and add a focused regression check for non-trivial behavior.
7. Run applicable checks. Report exact results and clearly label unavailable or unrun checks.
8. Before push, review the actual diff and satisfy the project's approval gates. Merge never authorizes deployment.
9. On failure, restore only the current attempt, verify restoration, and preserve unrelated work.
10. Report changed files, impact, acceptance results, residual risks, and approvals still needed.

## Working Memory

Use `memory/WORKING_STATE.md` only when handoff, parallel work, or multi-step progress benefits from it. Keep it concise, Git-ignored, local to the project, and non-authoritative. The coordinator is its sole writer; never store secrets, personal data, or raw transcripts.

## Verification

Passing selected local checks is not proof of production safety. Do not claim coverage for checks that were not run.
