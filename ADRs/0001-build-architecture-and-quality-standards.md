# ADR-0001: Build Architecture and Quality Standards

- Status: Accepted
- Date: 2026-05-04
- Owners: provenLedger maintainers

## Context

The project needs a production-style Gradle setup for a multi-module Java codebase that is consistent in local development and CI.

The main goals are:

- Keep module build files minimal and convention-driven.
- Centralize dependency and plugin governance.
- Enforce deterministic repository usage.
- Enforce formatting and testing as part of standard quality gates.
- Make CI behavior match local `./gradlew check`.

## Decisions

### 1) Use included build for build logic

- The project uses an included build: `build-logic/`.
- Root settings include it via `includeBuild("build-logic")`.
- Shared module conventions are implemented in precompiled script plugin `provenledger.java-conventions`.

Rationale:

- Keeps root and module build scripts small.
- Better separation than ad hoc per-module configuration.
- More production-friendly than keeping all conventions in each module build file.

### 2) Standardize Java build conventions in one plugin

`provenledger.java-conventions` defines common defaults:

- `java-library` plugin for Java modules.
- Java toolchain version from catalog (`java = 21`).
- UTF-8 encoding and release target alignment (`options.release`).
- JUnit Platform test execution for the `test` task.
- Shared test dependencies (`junit-jupiter`, `junit-platform-launcher`).

Rationale:

- Ensures all modules compile and test with the same baseline.
- Removes duplicated configuration from module-level build scripts.

### 3) Enforce formatting with Spotless and gate it in `check`

- Spotless is applied in the convention plugin.
- Java formatting rules:
  - `googleJavaFormat()`
  - `removeUnusedImports()`
  - `trimTrailingWhitespace()`
  - `endWithNewline()`
- `check` depends on `spotlessCheck`.

Rationale:

- Formatting is mandatory and consistent for every module using conventions.
- CI and local behavior are aligned through the same lifecycle task.

### 4) Centralize versions using `libs.versions.toml`

- Version catalog is stored in `gradle/libs.versions.toml`.
- Shared versions and aliases include project version, Java, JUnit, and Spotless plugin coordinate.
- Convention/build logic resolves external dependencies through catalog aliases where possible.

Rationale:

- Single source of truth for versions.
- Reduces stringly-typed dependency declarations and drift.

### 5) Forbid project-level repositories

In root `settings.gradle.kts`:

- `dependencyResolutionManagement.repositoriesMode = FAIL_ON_PROJECT_REPOS`
- Central repositories are declared in settings.

Rationale:

- Prevents accidental or unauthorized repositories from modules/plugins.
- Improves reproducibility and supply-chain governance.

### 6) CI standard: run `check` on push and pull requests

- GitHub Actions workflow `.github/workflows/gradle-check.yml` runs `./gradlew --no-daemon check`.
- Uses Java 21 (Temurin) and Gradle caching.

Rationale:

- Ensures PRs and branch pushes pass the same quality gate used locally.

## Consequences

Positive:

- Modules are easier to add and maintain.
- Build behavior is more deterministic across environments.
- Formatting and test rules are consistently enforced.
- Dependency/plugin versions are easier to manage centrally.

Trade-offs:

- Included build (`build-logic`) adds one more build boundary to understand.
- Gradle settings use incubating APIs in some places and require explicit suppression.
- Convention changes can impact all modules at once and should be reviewed carefully.

## Standards Followed

- Convention-over-configuration for multi-module Gradle builds.
- Centralized dependency/version management via version catalogs.
- Deterministic repository governance with settings-level control.
- CI quality gate via `check` lifecycle task.
- Automated code formatting as a non-optional baseline.

## Follow-ups

- Add additional modules that apply `provenledger.java-conventions` by default.
- Add static analysis and coverage thresholds (for example, Checkstyle/SpotBugs/JaCoCo) if required by release policy.
- Optionally split conventions by concern (for example, `java-conventions`, `quality-conventions`, `publishing-conventions`) as the repo grows.

