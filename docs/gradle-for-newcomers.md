# Gradle for Newcomers

This guide explains the Gradle layout in this repository in plain words.

## Quick Mental Model

- `settings.gradle.kts` = project map and global rules.
- `build.gradle.kts` = build behavior for one project.
- `build-logic/` = shared build rules reused by modules.

## What Each File Does

### `settings.gradle.kts` (root)

Use this file for structure and global policy:

- include modules (`include("domain")`)
- name the root project
- configure plugin resolution (`pluginManagement`)
- configure dependency repository policy (`dependencyResolutionManagement`)
- include shared conventions build (`includeBuild("build-logic")`)

Important policy in this repo:

- `RepositoriesMode.FAIL_ON_PROJECT_REPOS` means modules cannot define their own repositories.
- Repositories are centralized in settings for reproducible builds.

### `build.gradle.kts` (root)

This file is intentionally lean in this project.

Why:

- shared conventions are moved to `build-logic/`
- module-specific behavior lives in module build files

### `build-logic/` (included build)

This is a separate Gradle build that provides convention plugins.

Current convention plugin:

- `build-logic/src/main/kotlin/provenledger.java-conventions.gradle.kts`

It standardizes:

- Java toolchain/release/encoding
- JUnit test platform and test dependencies
- Spotless formatting rules
- `check` depends on `spotlessCheck`

## Why Repositories Appear in Multiple Places

You have two builds:

1. main app build (`provenLedger`)
2. included build (`build-logic`)

Each build resolves its own dependencies, so each has its own repository block.
This is expected, not accidental duplication.

## Version Management

Shared versions live in:

- `gradle/libs.versions.toml`

Examples in this repo include:

- Java version
- JUnit version
- Spotless plugin coordinate

Convention scripts read these values through `VersionCatalogsExtension`.

## Where to Change What

- Add a new module: `settings.gradle.kts` (`include("new-module")`)
- Add module-only dependency: `new-module/build.gradle.kts`
- Change shared Java/test/format rules: `build-logic/src/main/kotlin/provenledger.java-conventions.gradle.kts`
- Change shared versions: `gradle/libs.versions.toml`
- Change allowed repositories/policy: `settings.gradle.kts`

## Typical Commands

```zsh
./gradlew check
./gradlew test
./gradlew spotlessApply
./gradlew spotlessCheck
```

## Troubleshooting Tips

- If IDE shows unresolved Gradle symbols, reload the Gradle project.
- If a module adds `repositories { ... }` and build fails, that is expected with `FAIL_ON_PROJECT_REPOS`.
- If formatting fails in CI, run `./gradlew spotlessApply` locally and commit the changes.

