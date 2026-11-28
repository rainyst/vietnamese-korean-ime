# Vietnamese–Korean IME

Personal Android input method for entering Vietnamese through Hangul pronunciation.

## Build locally in WSL

```bash
export JAVA_HOME="$HOME/android-env/jdk"
export ANDROID_HOME="$HOME/android-env/android-sdk"
export PATH="$JAVA_HOME/bin:$PATH"
./gradlew --no-daemon test assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Pull requests and CI

Work on a feature branch; `main` is protected and accepts pull requests only.

```bash
git switch -c feat/short-description
# make and verify changes
git add <changed-files>
git commit -m "feat: short description"
git push -u origin HEAD
gh pr create --fill
```

Each PR runs `android-ci` (unit tests and debug APK build) and
`governance-validation`. The Android workflow uploads a downloadable APK
artifact retained for 14 days. GitHub Actions does not write to the repository
for PR validation.

The coordinator may request GitHub auto-merge only after classifying a change
as low risk, reviewing its diff, and confirming its acceptance checks and
required CI pass:

```bash
gh pr merge --auto --squash
```

Higher-risk, unclear, or insufficiently verified changes stop for user review.
There is no always-on code-writing bot; the assistant creates PRs when carrying
out an explicitly requested development task.

## Create a test release

After a version is ready on `main`, push a version tag, for example:

```bash
git switch main
git pull --ff-only
git tag -a v0.1.0 -m "v0.1.0"
git push origin v0.1.0
```

The tag workflow reruns tests, builds the debug APK, and attaches it to a
GitHub Release. This is an unsigned-for-Play debug build; Play Store publishing
and release signing are not configured.
