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
# judo-tatami-util — module agent doctrine

## Module purpose

This module makes the *provenance* of a JUDO model-to-model transformation outlive the
transformation itself. While an Epsilon ETL script runs, the engine knows which source
element produced which target elements — but that knowledge lives inside a live
`EtlModule`/`TransformationTrace` context and dies when the run ends. The ETL-context
extraction now lives in `judo-tatami-util-etl` (judo-tatami-base reactor); this Epsilon-free
module freezes the harvested map into a self-describing EMF resource: a pseudo trace metamodel
built at runtime (there is no `.ecore` on disk), whose `trace:Trace` entries record source
and target element **URIs as plain strings**. Because the entries are URIs rather than
object references, a trace survives serialization and can be re-resolved later against any
`ResourceSet` that loads the same models — which is what lets JUDO tooling answer "which
PSM element is this ASM class from?" long after the ETL run finished.

Callers are the JUDO transformation pipeline and its OSGi consumers: after running an ETL
step they call `EtlTransformationTraceExtractor.getTraceEObjectMapFromEtlExecutionContext` /
`getTransformationTraceFromEtlExecutionContext` (artifact `judo-tatami-util-etl`) to pull the
trace out of an `EtlExecutionContext`, then `createTraceModelResource*` here to persist it under a namespace URI, and
`resolveTransformationTraceAsEObjectMap` to turn a loaded trace resource back into an
`EObject → List<EObject>` map. The whole module is one `@Slf4j` static facade class,
`TransformationTraceExtractor`; the trace-loading logic it fronts belongs to
`judo-tatami-core`, and this bundle exists so the platform gets a single import-free OSGi
entry point over it.

**Repository:** BlackBeltTechnology/judo-tatami-util
**License:** Eclipse Public License 2.0 (EPL-2.0)
**Java Version:** 21
**Build System:** Maven 3.9.4+ with Maven Wrapper (`./mvnw`)
**Packaging:** `bundle` (Felix maven-bundle-plugin) — OSGi bundle, not a plain jar
**Version:** `${revision}` property — currently `1.0.0-SNAPSHOT`

## Reactor map

`pom.xml` declares **no `<modules>`** — there is nothing to descend into. This is a leaf,
non-aggregator reactor producing exactly one artifact,
`hu.blackbelt.judo.tatami:judo-tatami-util`, packaging `bundle`; `./mvnw` at the root builds
the whole thing and there is no parent POM in this repository.

What the single POM contributes instead of submodules:

- Compiles the one source tree `src/main/java/hu/blackbelt/judo/tatami/util`, then wraps it
  with maven-bundle-plugin instructions `Export-Package: hu.blackbelt.judo.tatami.util.*` and
  `Import-Package: ${osgi-default-import}, *`. The **wildcard export** is load-bearing: any
  new class added to that package becomes public OSGi API the moment it compiles — there is
  no hand-written manifest to gate it.
- Pins the dependency set the facade signatures are made of: `judo-tatami-core`
  (`TransformationTraceLoader`, the delegated trace implementation), EMF (`org.eclipse.emf.ecore`,
  `.common`, `.ecore.xmi`) and Guava. No Epsilon dependency (removed by `split-etl-artifacts`).
- Runs `lombok-maven-plugin` delombok before `maven-javadoc-plugin`, so published javadoc
  documents Lombok-generated members (`@Slf4j`'s `log`) rather than the annotated original.
  Removing `lombok-maven-plugin` breaks the javadoc build, not just the annotations.
- Carries every deploy/release profile (see below) and the `${revision}` version scheme.

## Directory Structure

```
judo-tatami-util/
├── src/
│   └── main/java/
│       └── hu/blackbelt/judo/tatami/util/
│           ├── AGENTS.md                           # per-file records for this directory
│           └── TransformationTraceExtractor.java   # the module's entire public surface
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

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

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

## Build Inputs Outside Any Source Directory

These govern the build but live in directories that carry no `AGENTS.md`; their behaviour is
recorded here as architecture, not as a per-file index.

- **`.mvn/jvm.config`** — `--add-opens` flags required for EMF reflection under the Java 21
  module system. Missing or edited-away flags surface as `InaccessibleObjectException` during
  the build, not at runtime.
- **`.mvn/extensions.xml`** — Maven wagon extensions (WebDAV, file, build-time,
  profile-activator). Deploy profiles depend on these being resolvable.
- **`logback-test.xml`** — Logback configuration used during test execution; raising or
  silencing EMF/Epsilon test output means editing this file, not the tests.
- **`.github/workflows/build.yml`** — main CI pipeline: build, test, deploy, SonarQube
  analysis (https://sonar.judo.technology).
- **`.github/workflows/release.yml`** — manual release trigger; opens PRs on `master` and
  `develop`.
- **`.github/dependabot.yml`** — dependency auto-updates, deliberately ignoring guava, slf4j
  and jruby (pinned for Epsilon/OSGi compatibility).

## Technology Stack

### Core Technologies
- **Eclipse EMF** (EObject, Resource, ResourceSet, URI) — model representation and persistence
- **judo-tatami-core** v1.1.4 — core transformation trace loading (delegated to)
- **Google Guava** v30.0-jre — collections
- **Project Lombok** v1.18.48 — `@Slf4j` logging annotation
- **OSGi** v6.0.0 — bundle packaging for runtime deployment

### Build & Quality
- **Maven Compiler Plugin** v3.10.1 (Java 21 source/target)
- **Maven Bundle Plugin** v5.1.8 (OSGi bundle packaging)
- **JUnit Jupiter** v5.9.1 + **Mockito** v5.25.0 + **Hamcrest** v2.2
- **JaCoCo** v0.8.16 (code coverage)
- **SonarQube** v3.9.1.2184 (code quality — https://sonar.judo.technology)
- **Maven Surefire** v3.5.1 (test execution)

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

1. This is a **facade library** — all methods in `TransformationTraceExtractor` delegate to `TransformationTraceLoader` from judo-tatami-core. The two ETL-context methods moved to `judo-tatami-util-etl`. Changes to trace logic should be made in judo-tatami-core, not here.
2. The trace model is a **pseudo EMF metamodel** created at runtime (not from a `.ecore` file). The namespace URI follows the pattern `http:///www.blackbelt.hu/meta/trasformation/trace/{namespace}` — the misspelling is part of the wire format; do not correct it.
3. Trace URIs are resolved against `ResourceSet` instances — the source and target models must be loaded with matching URIs for trace resolution to work.
4. The project is packaged as an **OSGi bundle** via `maven-bundle-plugin` — the `hu.blackbelt.judo.tatami.util.*` package is exported by wildcard.
5. Javadoc is generated from **delombok** output (not directly from annotated sources) to ensure Lombok-generated methods are documented.
6. `openspec/changes/split-etl-artifacts` made this artifact Epsilon-free (the ETL half is `judo-tatami-util-etl`) — never add Epsilon-typed signatures here.

## Related Documentation

- [README.md](README.md) — Project overview with architecture and dependency diagrams
- [CONTRIBUTING.md](CONTRIBUTING.md) — Contribution guidelines and development commands
- [.github/CIFLOW.md](.github/CIFLOW.md) — Branching strategy, versioning policy, and CI/CD workflow diagrams
- [judo-community](https://github.com/BlackBeltTechnology/judo-community) — Parent aggregator project documentation
- `src/main/java/hu/blackbelt/judo/tatami/util/AGENTS.md` — per-file records for the source directory

<!-- dox-doctrine -->
## Documentation Update Protocol (WRITE discipline)

Per-directory `AGENTS.md` files form a tree. Each directory `AGENTS.md` is the
per-file record for the files in that directory. This module-root `AGENTS.md`
holds doctrine + architecture pointers only — never a per-file index.

**Keep the root lean.** This file loads into every agent turn — every byte costs
tokens on every turn. A verbose root file buries the rules the model must follow
(signal dilution) and measurably degrades adherence; a lean file keeps doctrine
salient. Default assumption: your update does NOT belong in the root — route it
by the table below.

**Route every doc update by kind:**

| Kind of update | Goes in |
|---|---|
| New file in a directory, or its per-file detail / change history | Nearest directory `AGENTS.md`. Add a `` | `<basename>` | <purpose> | `` row, path-alphabetical. |
| Data flow, protocol, architecture rationale | `docs/architecture.md` or a `docs/<topic>.md` |
| End-user / developer setup | `README.md` |
| Cross-cutting rule every agent needs every turn (rare) | this module-root `AGENTS.md` |

**Read before editing (chain walk).** Before editing a file, read the nearest
`AGENTS.md` chain root→leaf so you know the file's recorded purpose, contracts,
and change history. Do not edit blind.

**Update after editing (closeout pass).** After changing a file, update its row
in the nearest directory `AGENTS.md`: find the file's row, update its purpose in
place; if absent, add it in path-alphabetical order. New directory → scaffold
its `AGENTS.md`. One row per file. The purpose carries a one-line summary, key
exported symbols, contracts/invariants, and `See change: <id>` history.

**Row style (caveman).** Short declarative fragments. Drop articles. Subject →
verb → object, present tense. One fact per row. Prefer concrete tokens (paths,
symbols, env vars) over prose. Keep identifiers verbatim.

**Size rule — split an over-large directory `AGENTS.md` file-based.** pi
auto-injects a directory `AGENTS.md` on every turn when cwd sits at/below it, so
an over-large directory `AGENTS.md` is not supported. Split it file-based: a row
exceeding the length threshold promotes to a per-file `<File>.AGENTS.md`
sidecar carrying that file's full detail (including every `See change:`). The
sidecar is pull-only — its name is not `AGENTS.md`, so pi never auto-injects it
— yet it stays search-indexed (`agents` doc_type). The directory `AGENTS.md`
keeps a one-line summary plus a `→ see `<File>.AGENTS.md`` pointer. Rows within
the threshold stay verbatim (lossless).

## Finding docs (READ discipline)

`kb_*` tools are faster and cheaper than raw search — they return a one-line
purpose + key exports per file, not raw bytes. **This fires on the ACTION, not
the intent** — before you `grep`/`rg` for a symbol, `cat`/read a file to learn
what it does, or chase an import, the kb call goes first. It fires **even
mid-task when you already know the file**; knowing the file does not exempt you.
When your reflex is the left column, run the right column instead:

| You're about to… | Do this FIRST instead |
|---|---|
| `grep -rn "SymbolName" src/` — find where a fn / type / const lives | `kb_search --doc-type agents "SymbolName"` — tree indexes key exports per file |
| `grep -rn "feature\|topic" src/` — how does X work / where's X handled | `kb_search "feature topic"` |
| `cat` / read a file just to learn its purpose before editing | `kb agents <path>` — one-line purpose + exports + change history |
| chase imports / callers across files | `kb_neighbors <path\|heading>` |
| read one doc section in full | `kb_get <path> <section>` |

**Fall-through (explicit):** if the kb call returns nothing relevant, `rg` /
source read is allowed — then add the missing directory `AGENTS.md` row per the
WRITE discipline. kb does NOT replace grep; it goes first.

<!-- dox-check -->
## Pull request check for `AGENTS.md` rows

Which files need a row: files in a directory that has an `AGENTS.md`. Files in the repository root need none, and files
in an existing directory without an `AGENTS.md` need none until it gets one; never add them to this file. A new source
directory gets its own `AGENTS.md`. Without the `kb_*` tools, search with `rg` and read the files directly.

`.github/workflows/dox.yml` reports on a pull request: a changed file whose row was not updated, a deleted file that still
has a row, and in `src/` also a new file without a row, a new directory without an `AGENTS.md`, and a new row that
names a missing file. It does not ask for changes to `pom.xml` rows. With `--mode warn` in the workflow it only reports, with `--mode fail` it fails the pull request.
Run it before you push: `python3 .github/scripts/check-dox.py --base origin/develop` (`origin/master` in a repository
without `develop`).

Rows still right after the change? End a commit message with an empty line and then this line:
`Dox-Unchanged: <reason>`
It counts for every unchanged row of the pull request, so read them all first.
