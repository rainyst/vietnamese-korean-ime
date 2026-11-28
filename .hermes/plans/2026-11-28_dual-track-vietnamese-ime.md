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
- Private GitHub repository `rainyst/vietnamese-korean-ime` is created; initial push and GitHub workflow execution are pending. The working tree includes the governance bundle, Android build scaffold, first installable IME service, and local CI/release workflow changes. No commit or remote push has been made.
- Bootstrap verification: source unittest suite — 5 passed; source policy validator — passed; `uv lock --project env --check` and shell syntax checks — passed; generated project validator — passed when run from the generated project directory.
- WSL user-space JDK/Android SDK/Gradle and Windows D: SDK/AVD are provisioned; see environment evidence below. No sudo/admin install was needed.
- The first Android app slice exists and passed `./gradlew test assembleDebug`, AVD installation, and IME selection; see environment evidence below.
- The user's GitHub subscription tier is not exposed in the available account API response. Do not upgrade billing or alter repository visibility; verify branch-rule/auto-merge availability after the initial push. If unavailable, retain PR CI/artifacts and use human-approved merges.
- The user explicitly approved creating a private GitHub repository, publishing this project there, PR CI with APK artifacts, tag-triggered GitHub Releases, and risk-gated auto-merge where the account plan supports protected branch rules. Never change visibility, upgrade billing, or publish to Play without separate approval.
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

1. The user requested Windows Android tooling under `D:\vibe_coding\android-dev`; keep source/build work in the existing WSL project unless the user requests moving it. Verify the integration path and prepare an exact tool/install proposal; do not install or change system configuration before separate approval.
2. Complete the first verified app slice: minimal Kotlin project, Gradle wrapper, debug build, and AVD installation. Record exact tool versions and checks in this repository.
3. Add dictionary entry/CSV validation and unit tests for word ranking, exact 3-/4-word sentence matching, and no-match behavior.
4. Add the transient FIFO queue and unit tests for enqueue, word consumption, sentence-window matching, and the agreed buffer-reset rules.
5. Implement the IME-local input buffer and candidate groups. Verify that pending Hangul is not sent to the target editor if that remains the chosen boundary; only explicit commit actions call `InputConnection.commitText()`. Suppress candidates in sensitive fields.
6. Run the 30-scenario AVD checklist. Only after it passes, collect Galaxy model/Android/One UI details and conduct a real-device smoke test.

Risk and approval gates

- Governance bootstrap: low risk and complete. It touched only the newly created sibling project; recovery would remove only that new project directory before app work. Verification is recorded above.
- Android toolchain installation: elevated because it changes the developer system and may install SDK/emulator components. The selected candidate is WSL source/build plus Windows-hosted AVD; the integration path and available disk space are not verified. No installation has been authorized or performed. Report exact components, disk/system impact, recovery, and checks before installation; wait for explicit approval.
- Candidate setup for approval (not executed): WSL user-space JDK 17 plus Android SDK build packages; use the repository Gradle wrapper rather than installing global Gradle. Install Windows Android Studio under `D:\vibe_coding\android-dev\studio`, SDK under `D:\vibe_coding\android-dev\sdk`, and one x86_64 AVD under that root using WHPX. Build in WSL, stage the APK under a Windows-mounted path, and install it with Windows `adb.exe`. Pin exact stable SDK/plugin versions when creating the app scaffold.
- Setup impact and preconditions: Android Studio plus Emulator requires at least 16 GB free disk and recommends a 32 GB SSD; the Windows host reports Windows 11 Home, an Intel i9-11900F, and about 32 GiB RAM, but D: free disk was not verified. WSL's Android SDK adds more storage. Windows virtualization/WHPX readiness is unverified; enabling WHPX requires a reboot after the feature is installed. Do not change BIOS settings or disable WSL's Virtual Machine Platform without separate approval.
- Setup recovery and verification: remove the user-level Android Studio/SDK/AVD and WSL JDK/SDK directories; if WHPX was enabled, reverting that feature may require another reboot. Verify WSL Java and Gradle build, Windows `emulator -accel-check`, `adb.exe devices`, and APK installation from the WSL build output. Stop before install if free space is insufficient, acceleration is unavailable, or BIOS changes are required.
- IME input buffering and editor commit: elevated/uncertain, not low risk. A memory-only buffer avoids rewriting already committed text, but it changes normal keyboard expectations: pending Hangul may not appear in the target field, and input can be lost if the IME is stopped before an explicit commit. Affected components are the IME service/view, pending queue, `InputConnection`, and local dictionary. Typed input remains transient; no external service or deployment is planned.
- The user approved strict editor-independent Hangul composition: the IME must maintain its own 2-beolsik composition and backspace state. Space queues a token; only explicit Vietnamese selection or “한글 그대로” for the oldest token commits text. An editor-visible composing region could delegate provisional display/caret behavior to `InputConnection`, but would expose unconfirmed Hangul to the target app. Add focused tests for composition/backspace; benchmark local candidate refresh against the existing p95 target before adding indexes or asynchronous machinery.
- Earlier tracked-span replacement is not approved and is not the current proposal. Do not track offsets into or rewrite text already committed to the editor. Focus loss is treated as an attempt to commit raw Hangul only to the original still-valid connection; an invalid connection means discard. An unexpected process kill may still lose the memory-only buffer before a callback runs.
- Recovery for the app slice: keep the pending buffer in memory only; never persist or log it. Never commit to a newly focused field. AVD verification is mandatory before device use; unexpected process termination retains a residual input-loss risk.
- No remote repository creation, push, publication, or deployment is included without separate approval.

Immediate next gates

1. [DONE] WSL build + Windows AVD path verified; installable IME slice built, installed, and selected.
2. [IN PROGRESS] Add PR test/build workflow with a 14-day APK artifact and version-tag-only private Release workflow; locally run Gradle tests/build and governance validator.
3. [BLOCKED ON DIFF REVIEW] Inspect the complete initial commit candidate, create and push `main`, then verify private repo metadata and hosted checks. Do not push before the user reviews the actual staged diff.
4. Check whether this private repo/account supports required branch checks and auto-merge. Enable low-risk auto-merge only with explicit machine-checkable eligibility and required CI; otherwise keep PR merge human-approved without changing visibility or billing.
5. Grill-me and TDD the next app slice: Hangul composition/backspace and focus-loss behavior.

Verification commands after the app/toolchain exists

- `./gradlew test`
- `./gradlew assembleDebug`
- AVD install and manual 30-scenario checklist; add instrumented checks only where the Android IME APIs can be exercised reliably.
- `python3 validate_governance.py` from `/home/agentdev/vietnamese-korean-ime` after governance-document changes.
