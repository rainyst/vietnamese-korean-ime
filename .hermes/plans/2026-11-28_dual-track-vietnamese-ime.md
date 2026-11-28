# Vietnamese–Korean IME and Governance Dogfooding Plan

Status: governance bootstrap complete; WSL build toolchain and Windows AVD verified; first app slice (installable IME service) built, installed, and selected on the AVD.
Date: 2026-11-28

Goal

Build a personal-use Android IME that lets the user enter Vietnamese using Hangul pronunciation, select word or sentence candidates, and continue normal Korean typing. At the same time, exercise the current development-governance system on a real multi-step project and improve it only when a concrete, reproducible gap is found.

Task contract

User-approved product scope

- New sibling project: `/home/agentdev/vietnamese-korean-ime`; keep `/home/agentdev/ptt_keyboard` as the governance/bootstrap workspace.
- Standalone Android IME; Samsung Keyboard remains selectable. Emulator first, Galaxy verification after.
- Korean 2-beolsik input. Vietnamese is inserted only after user selection; no automatic translation.
- User-curated local word and sentence dictionary. Proposed CSV: `kind,vietnamese,hangul_input,korean_gloss`; word rows contain one Hangul token and phrase rows contain three or four space-separated Hangul words.
- Word candidates use normalized exact, prefix, then Hangul edit-distance matching. Sentence candidates require exact consecutive 3- or 4-word matching; no fuzzy sentence matching. Sentence candidates take priority when a matching queue window exists.
- Approved input boundary: keep pending Hangul input and candidate matching in IME memory; show uncommitted Hangul only in the keyboard UI, not the target editor. Space adds a token to the memory queue. A dedicated “한글 그대로” action commits only the oldest pending token; a word or phrase candidate commits its selected Vietnamese result. On focus loss, try to commit pending Hangul to the same still-valid editor connection; if unavailable/invalid, discard it and never send it to a newly focused field.
- Candidate lookup should refresh during Hangul input as the in-memory composition changes, and after each space-delimited token; do not wait until a full phrase is entered to show word suggestions. Matching remains local.
- No `INTERNET` permission, typed-text history, logs, analytics, cloud sync, scraping, or candidate suggestions in password/sensitive fields. Persist the dictionary only. Private test APK releases are allowed only from an explicitly supplied version tag; Play Store publication remains out of scope.

Approved word acceptance targets

- Exact word aliases rank first in 100% of tested cases.
- The intended entry appears in the top three for at least 27 of 30 labeled word near-match cases (90%).
- In 20 deliberate no-match word cases, no word candidate appears and Hangul remains unchanged.
- Candidate lookup p95 is at most 100 ms with 1,000 mixed word/sentence entries on the selected AVD.

Sentence and queue acceptance targets

- Every exact 3- or 4-word sentence fixture is returned before word suggestions for that queue head; a mismatched sequence returns no sentence candidate. Word candidates may still be shown for individual queued tokens.
- Queue tests prove FIFO order, no silent loss, single-word Vietnamese selection, sentence-window consumption, “한글 그대로” commitment of only the oldest token, and correct behavior for the agreed buffer-reset rules.
- At least 30 AVD scenarios will cover Korean composition in the IME UI, queue updates, sentence priority, explicit selection/confirmation, no-match behavior, focus loss with valid and invalid connections, and sensitive fields. Editor span replacement is not an acceptance requirement unless the user later chooses that architecture.
- A selected entry inserts the exact stored Vietnamese text. Existing separators are preserved so replacement does not add duplicate spaces.

Non-goals

- Free-form translation, speech input, multiple dialect coverage, complete dictionary editing, cloud services, third-party scraping, public distribution, and Play Store publication.
- Product-principle IDs: none adopted for this personal MVP; no product constitution is required unless durable product principles become useful.

Current evidence and baseline

- The current workspace is the governance/bootstrap prototype and has unrelated uncommitted bootstrap work. Do not reset, clean, or repurpose it.
- The public GitHub repository `rainyst/vietnamese-korean-ime` is live; initial commit `54c862a37198332ca2e0f3e7d4a5d2718904fe2e` is pushed. Hosted Android CI passed and uploaded the 14-day debug APK artifact.
- Bootstrap verification: source unittest suite — 5 passed; source policy validator — passed; `uv lock --project env --check` and shell syntax checks — passed; generated project validator — passed when run from the generated project directory.
- WSL user-space JDK/Android SDK/Gradle and Windows D: SDK/AVD are provisioned; see environment evidence below. No sudo/admin install was needed.
- The first Android app slice exists and passed `./gradlew test assembleDebug`, AVD installation, and IME selection; see environment evidence below.
- Public repository visibility was explicitly approved; billing was not changed. Auto-merge is enabled and `main` protection was successfully configured.
- The user explicitly approved making the project public, publishing this project, PR CI with APK artifacts, tag-triggered GitHub Releases, and risk-gated auto-merge. Never alter billing or publish to Play without separate approval.
- The protected `main` branch requires a PR, current `android-ci` and `governance-validation` checks, resolved conversations, and forbids force-push/deletion; admins are included. Auto-merge is enabled with zero mandatory approvals for this solo-maintainer project; the coordinator requests it only after classifying a PR as low risk.
- Use the `grill-me` skill to interview and refine future non-trivial development plans in this project, as requested by the user; do this before implementation, not for trivial fixes.

Environment evidence (recorded 2026-11-28, user approved the D: layout and continued work):

- WSL user-space toolchain at `~/android-env/`: Temurin JDK 17.0.21.1+2, Android cmdline-tools 11076708, SDK packages platform-tools + platforms;android-35 + build-tools;35.0.0, Gradle 8.10.2 (wrapper generated into the repo; no sudo, no global installs).
- Windows tools at `D:\vibe_coding\android-dev\`: `jdk\` (Temurin 17 zip), `sdk\` (cmdline-tools 11076708, platform-tools, emulator, system-images;android-35;google_apis;x86_64), `avd\vnkr` (Pixel 6 definition, moved from `C:\Users\a\.android\avd` with `vnkr.ini` path repointed; launch commands must set `ANDROID_AVD_HOME=D:\vibe_coding\android-dev\avd` because `setx` was not approved). Skipped Android Studio GUI entirely; add it only if the user wants the IDE.
- WHPX 10.0.26100 was already installed and usable per `emulator -accel-check`; no reboot was needed. Emulator cold boot took 41.8 s.
- First slice verification: `./gradlew test assembleDebug` → BUILD SUCCESSFUL (62 tasks); `adb install app-debug.apk` → Success; `ime enable` + `ime set` → `default_input_method=kr.personal.vnime/.ImeService` on emulator-5554. Emulator stopped after verification.
- Unpinned future decision: compileSdk/targetSdk 35, AGP 8.7.3, Kotlin 2.0.21, minSdk 26.

Two workstreams

A. Development-environment/governance work

1. Apply the current governance bundle to the app repository and use its `AGENTS.md`, task contract, risk gates, tests, and local working memory only when useful. Bootstrap is complete.
2. For each meaningful phase, record any friction with a reproducer or missing acceptance check. Change the governance source only when the gap is concrete; add a regression test and run the governance suite. Do not create speculative process artifacts.
3. Keep governance-source edits in `/home/agentdev/ptt_keyboard` separate from app changes. Preserve its existing dirty worktree; never copy project state into global memory.

B. Vietnamese IME work

1. Windows Android tooling is installed under `D:\vibe_coding\android-dev`; source/build remains in the WSL app repository. The WSL-build/Windows-AVD path is verified.
2. [DONE] First Kotlin/Gradle slice builds and installs on the AVD; versions and checks are recorded above.
3. Add dictionary entry/CSV validation and unit tests for word ranking, exact 3-/4-word sentence matching, and no-match behavior.
4. Add the transient FIFO queue and unit tests for enqueue, word consumption, sentence-window matching, and the agreed buffer-reset rules.
5. Implement the IME-local input buffer and candidate groups. Verify that pending Hangul is not sent to the target editor if that remains the chosen boundary; only explicit commit actions call `InputConnection.commitText()`. Suppress candidates in sensitive fields.
6. Run the 30-scenario AVD checklist. Only after it passes, collect Galaxy model/Android/One UI details and conduct a real-device smoke test.

Risk and approval gates

- Governance bootstrap and Android toolchain setup are complete; user-level paths, versions, recovery, and verification evidence are recorded above. No BIOS changes or reboot were needed.
- GitHub public publication and workflow setup were explicitly approved. `main` protection and auto-merge were enabled; recovery is possible through repository settings, but the public visibility may already have been cached or cloned. Do not revert visibility without a separate request.
- IME input buffering and editor commit remain elevated/uncertain, not low risk. A memory-only buffer avoids rewriting already committed text but may lose pending input if the IME process stops before explicit commit. Keep pending input transient, never persist/log it, and never commit it to a newly focused field.
- The user approved strict editor-independent Hangul composition: the IME must maintain its own 2-beolsik composition and backspace state. Space queues a token; only explicit Vietnamese selection or “한글 그대로” for the oldest token commits text. Test composition/backspace and focus loss; benchmark candidate refresh before optimizing.
- No Play Store publication or signing-key setup is included; both need separate approval.

Immediate next gates

1. [DONE] WSL build + Windows AVD verified; installable IME slice built, installed, and selected.
2. [DONE] Public GitHub repo, PR CI with 14-day debug APK artifacts, tag-based Release workflow, protected `main`, auto-merge setting, and hosted Android CI build verified.
3. [NEXT] Exercise a feature branch → PR → required Android/governance checks → coordinator-requested low-risk auto-merge. Do not create an always-on code-writing bot; the assistant creates PRs when implementing requested changes.
4. Grill-me and TDD the next app slice: Hangul composition/backspace and focus-loss behavior.

Verification commands after the app/toolchain exists

- `./gradlew test`
- `./gradlew assembleDebug`
- AVD install and manual 30-scenario checklist; add instrumented checks only where the Android IME APIs can be exercised reliably.
- `python3 validate_governance.py` from `/home/agentdev/vietnamese-korean-ime` after governance-document changes.
