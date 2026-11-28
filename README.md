# Vietnamese–Korean IME

Personal Android input method for entering Vietnamese through Hangul pronunciation.

## Demo dictionary format

The current sample dictionary is `demoDictionary` in
`app/src/main/java/kr/personal/vnime/PendingTokenQueue.kt`. Add entries using
`DictionaryEntry(type, pronunciation, vietnamese)`:

```kotlin
// A single Hangul pronunciation token; prefixes can suggest this entry.
DictionaryEntry(DictionaryType.WORD, listOf("반다"), "bánh đa")

// A sentence entered as one continuous pronunciation token.
DictionaryEntry(DictionaryType.SENTENCE, listOf("반다쯥더"), "bạn đã giúp đỡ")

// A sentence entered as three space-separated pronunciation tokens.
DictionaryEntry(DictionaryType.SENTENCE, listOf("씬", "깜", "언"), "Xin cảm ơn")
```

Use `WORD` for a word and `SENTENCE` for a complete phrase. Keep the Vietnamese
value exactly as it should be inserted; omit punctuation when it should not be
committed. A one-item `pronunciation` list matches a composing token by exact
match, prefix, then (for words) a one-edit fallback. Multi-item sentence entries
match completed tokens in order. `PendingTokenQueueTest` exercises the shipped
demo data and candidate ranking.

Current sample results include `반 → bạn`, `반다 → bánh đa`, `반미 → bánh mì`,
and `반다쯥더 → bạn đã giúp đỡ`. These are pronunciation examples, not a full
Vietnamese dictionary.

## Build locally in WSL

```bash
export JAVA_HOME="$HOME/android-env/jdk"
export ANDROID_HOME="$HOME/android-env/android-sdk"
export PATH="$JAVA_HOME/bin:$PATH"
./gradlew --no-daemon test assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Install on the Windows emulator

Build and copy the APK from the WSL project directory:

```bash
export JAVA_HOME="$HOME/android-env/jdk"
export ANDROID_HOME="$HOME/android-env/android-sdk"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
./gradlew --no-daemon test assembleDebug
cp app/build/outputs/apk/debug/app-debug.apk /mnt/d/vibe_coding/android-dev/app-debug-vnkr.apk
```

Start the existing `vnkr` AVD from Windows PowerShell if it is not already
running:

```powershell
$env:ANDROID_AVD_HOME = 'D:\vibe_coding\android-dev\avd'
& 'D:\vibe_coding\android-dev\sdk\emulator\emulator.exe' -avd vnkr
```

Install and select the IME from PowerShell:

```powershell
$adb = 'D:\vibe_coding\android-dev\sdk\platform-tools\adb.exe'
& $adb devices
& $adb install -r 'D:\vibe_coding\android-dev\app-debug-vnkr.apk'
& $adb shell ime enable 'kr.personal.vnime/.ImeService'
& $adb shell ime set 'kr.personal.vnime/.ImeService'
& $adb shell settings get secure default_input_method
```

The last command should print `kr.personal.vnime/.ImeService`. In the emulator,
focus a text field and type `반`, `반다`, or `반미`. The composing preview shows
suggestions; press the keyboard's `공백` key to complete the token and enable
candidate selection. Tap a Vietnamese candidate to insert it. You can switch
back to the previous keyboard from Android's keyboard selector.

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
