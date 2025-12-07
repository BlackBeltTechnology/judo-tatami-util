<!-- OPENSPEC:START -->
# OpenSpec Instructions

These instructions are for AI assistants working in this project.

Always open `@/openspec/AGENTS.md` when the request:
- Mentions planning or proposals (words like proposal, spec, change, plan)
- Introduces new capabilities, breaking changes, architecture shifts, or big performance/security work
- Sounds ambiguous and you need the authoritative spec before coding

Use `@/openspec/AGENTS.md` to learn:
- How to create and apply change proposals
- Spec format and conventions
- Project structure and guidelines

Keep this managed block so 'openspec update' can refresh the instructions.

<!-- OPENSPEC:END -->
# Judo Tatami Util - Project Documentation

## Project Overview


**Repository:** BlackBeltTechnology/judo-tatami-util
**License:** Eclipse Public License 2.0 (EPL-2.0)
**Java Version:** 21
**Build System:** Maven 3.9.4+ with Maven Wrapper (`./mvnw`)

1. Provides a facade for managing EMF model transformation traces produced by Epsilon ETL executions
2. Extracts source-to-target EObject mappings from ETL execution contexts and converts them to URI-based pseudo trace models
3. Wraps `TransformationTraceLoader` from judo-tatami-core with a simplified static API
4. Packaged as an OSGi bundle for integration into the JUDO platform runtime

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Directory Structure

```
judo-tatami-util/
├── src/
│   └── main/java/
│       └── hu/blackbelt/judo/tatami/util/
│           └── TransformationTraceExtractor.java   # Single public utility class
├── pom.xml                  # Maven build configuration (bundle packaging)
├── logback-test.xml         # Test logging configuration
├── .mvn/
│   ├── extensions.xml       # Maven wagon extensions
│   └── jvm.config           # JVM --add-opens flags for Java 21
├── .github/
│   └── workflows/           # GitHub Actions CI/CD pipelines
├── .vscode/settings.json    # VS Code Java settings
├── .zed/settings.json       # Zed editor Java settings
├── AGENTS.md                # This file
├── README.md                # Project overview with architecture diagrams
├── CONTRIBUTING.md          # Contribution guidelines
└── openspec/                # OpenSpec configuration
```

## Core Modules

This is a **single-module** Maven project (no submodules).

| Component | Type | Purpose |
|-----------|------|---------|
| `TransformationTraceExtractor` | Static utility class | Facade over `TransformationTraceLoader` — extracts, converts, and resolves ETL transformation traces |

### Key Methods

| Method | Purpose |
|--------|---------|
| `resolveTransformationTraceAsEObjectMap` | Resolves trace entries back to source/target EObject pairs using ResourceSets |
| `getTransformationTraceFromEtlExecutionContext` | Extracts trace EObject list from an Epsilon ETL execution context |
| `getTraceEObjectMapFromEtlExecutionContext` | Flattens ETL transformation trace into an EObject map |
| `createTraceResourceSet` | Creates an EMF ResourceSet configured for pseudo trace models |
| `createTraceModelResourceFromEObjectMap` | Converts an EObject map to a persisted trace model Resource |
| `createTraceModelResourceFromTraceList` | Converts a trace entry list to a persisted trace model Resource |
| `createTraceModelResource` | Creates an empty trace model Resource for manual population |

## Technology Stack

### Core Technologies
- **Eclipse EMF** (EObject, Resource, ResourceSet, URI) — model representation and persistence
- **Epsilon Runtime** v2.8.0 — ETL model-to-model transformation engine
- **judo-tatami-core** v1.1.4 — core transformation trace loading (delegated to)
- **Google Guava** v30.0-jre — `ImmutableMap` for Epsilon module configuration
- **Project Lombok** v1.18.34 — `@Slf4j` logging annotation
- **OSGi** v6.0.0 — bundle packaging for runtime deployment

### Build & Quality
- **Maven Compiler Plugin** v3.10.1 (Java 21 source/target)
- **Maven Bundle Plugin** v5.1.8 (OSGi bundle packaging)
- **JUnit Jupiter** v5.9.1 + **Mockito** v4.8.0 + **Hamcrest** v2.2
- **JaCoCo** v0.8.12 (code coverage)
- **SonarQube** v3.9.1.2184 (code quality — https://sonar.judo.technology)
- **Maven Surefire** v3.5.1 (test execution)

## Build Commands

```sh
# Full build and install to local repository
./mvnw clean install

# Run all tests
./mvnw clean test

# Run a single test class
./mvnw test -Dtest=TransformationTraceExtractorTest

# Run a single test method
./mvnw test -Dtest=TransformationTraceExtractorTest#testMethodName

# Generate code coverage report
./mvnw clean test jacoco:report

# Deploy to JUDO Nexus (snapshots)
./mvnw -P release-judong deploy

# Deploy to Maven Central
./mvnw -P sign-artifacts,release-central deploy
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `sign-artifacts` | GPG-sign artifacts for release |
| `release-dummy` | Deploy to local `/tmp/` for testing |
| `release-judong` | Deploy to JUDO Nexus (https://nexus.judo.technology) |
| `release-central` | Deploy to Maven Central via Sonatype OSSRH |
| `generate-github-asciidoc-diagrams` | Generate HTML documentation with PlantUML diagrams |
| `update-source-code-license` | Update EPL-2.0 license headers in source files |

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Maven build configuration — dependencies, plugins, profiles, OSGi bundle instructions |
| `.mvn/jvm.config` | JVM `--add-opens` flags required for EMF/reflection on Java 21 |
| `.mvn/extensions.xml` | Maven wagon extensions (WebDAV, file, build-time, profile-activator) |
| `logback-test.xml` | Logback configuration for test execution logging |
| `.github/workflows/build.yml` | Main CI pipeline — build, test, deploy, SonarQube analysis |
| `.github/workflows/release.yml` | Manual release trigger — creates PRs on master and develop |
| `.github/dependabot.yml` | Dependency auto-updates (ignores guava, slf4j, jruby) |

## Development Environment

**Required:**
- Java 21 JDK
- Maven 3.9.4+

**Optional:**
- VS Code with Java extension (settings provided in `.vscode/settings.json`)
- Zed editor (settings provided in `.zed/settings.json`)

> **Note:** The `.mvn/jvm.config` file contains `--add-opens` flags necessary for EMF reflection to work with Java 21's module system. If builds fail with `InaccessibleObjectException`, verify this file is present and correct.

## Git Workflow

- **Main Branch:** `develop`
- **Versioning:** `${revision}` property — currently `1.0.0-SNAPSHOT`
- **Dynamic snapshot format:** `major.minor.qualifier.YYYYMMDD_HHMMSS_commitId_branchName`
- **Branching model:** GitFlow — see [CIFLOW.md](.github/CIFLOW.md) for full details
- **Commit rule:** Every commit must reference a JIRA ticket (`JNG-xxx`)

## Important Notes

1. This is a **facade library** — all methods in `TransformationTraceExtractor` delegate to `TransformationTraceLoader` from judo-tatami-core. Changes to trace logic should be made in judo-tatami-core, not here.
2. The trace model is a **pseudo EMF metamodel** created at runtime (not from a `.ecore` file). The namespace URI follows the pattern `http:///www.blackbelt.hu/meta/trasformation/trace/{namespace}`.
3. Trace URIs are resolved against `ResourceSet` instances — the source and target models must be loaded with matching URIs for trace resolution to work.
4. The project is packaged as an **OSGi bundle** via `maven-bundle-plugin` — the `hu.blackbelt.judo.tatami.util.*` package is exported.
5. Javadoc is generated from **delombok** output (not directly from annotated sources) to ensure Lombok-generated methods are documented.

## Related Documentation

- [README.md](README.md) — Project overview with architecture and dependency diagrams
- [CONTRIBUTING.md](CONTRIBUTING.md) — Contribution guidelines and development commands
- [.github/CIFLOW.md](.github/CIFLOW.md) — Branching strategy, versioning policy, and CI/CD workflow diagrams
- [judo-community](https://github.com/BlackBeltTechnology/judo-community) — Parent aggregator project documentation
