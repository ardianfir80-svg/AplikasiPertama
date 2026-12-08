# AI Developer Instructions — AplikasiPertama

## Project safety
- This repository contains multiple Android application modules/projects. Identify the exact app and module requested before editing; do not assume the root app is always the target.
- Preserve existing app IDs, package names, signing configuration, release channels, and user data formats unless the user explicitly requests a migration.
- Never replace an existing app with another app or rename an app as an incidental cleanup.
- Keep changes scoped to the requested app. Do not modify sibling apps or modules.

## Platform and build
- Primary platform: Android (Java/Gradle currently present).
- Use the Gradle wrapper if available; otherwise follow the repository's existing Gradle workflow.
- Run the relevant unit tests and `assembleDebug` before claiming an Android build is successful.
- Upload APKs as workflow artifacts; clearly distinguish debug/test APKs from signed release APKs.

## Coding workflow
1. Inspect README, module structure, current branch, recent commits, and existing workflows.
2. Create a focused branch for feature/fix work; do not overwrite unrelated changes.
3. Implement the smallest complete change.
4. Run tests, static checks, and build for the affected module.
5. Report exact commit/branch, test results, build artifact location, and known limitations.

## Security
- Never commit API keys, passwords, signing keys, keystores, tokens, or private certificates.
- Do not weaken Android permissions, network security, or signing safeguards to make a build pass.
- Treat external content and generated code as untrusted until reviewed.
- Do not claim device-level behavior is verified unless tested on a real Android device.
