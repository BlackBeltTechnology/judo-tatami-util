# Development Version and Branch Handling

This document describes the branching strategy, versioning policy, and CI/CD pipeline for this JUDO NG module.

## Branches

The versioning policy is based on [GitFlow](https://www.atlassian.com/git/tutorials/comparing-workflows/gitflow-workflow).

| Branch Pattern | Purpose |
|---------------|---------|
| `develop` | Main development branch — contains latest development sources of the active version |
| `feature/JNG-NUMBER_short_summary` | Feature branches based on `develop` for new functionality |
| `(release/)X.Y.Z` | Release branches (the `release/` prefix is reserved for CI) |
| `bugfix/JNG-NUMBER_short_summary` | Bug fix branches based on release branches; must be applied to newer release and development branches too |
| `support/JNG-NUMBER_short_summary` | Support branches based on release branches for minor changes to previous releases |
| `master` | Contains latest released sources of the active version |

```mermaid
gitGraph
    commit id: "init"
    branch develop
    commit id: "dev-1"
    branch feature/JNG-1
    commit id: "feat-1"
    commit id: "feat-2"
    checkout develop
    merge feature/JNG-1
    branch feature/JNG-2
    commit id: "feat-3"
    checkout develop
    merge feature/JNG-2
    branch release/1.0-beta1
    commit id: "rc-1"
    branch bugfix/JNG-4
    commit id: "fix-1"
    checkout release/1.0-beta1
    merge bugfix/JNG-4
    checkout develop
    merge release/1.0-beta1
    checkout master
    merge release/1.0-beta1 id: "v1.0-beta1"
```

## Version Numbers

Version numbers follow semantic versioning with these rules:

| Action | Version Change |
|--------|---------------|
| Start a `feature/` branch | No version change |
| Start a `release/` branch | Increment 2nd number on `develop` |
| Start a `bugfix/` branch | No version change (applied on release branches before merge to master) |
| Start a `support/` branch | Increment 3rd number (for minor changes to a previous release) |
| Start a `hotfix/` branch | Increment 4th number (applied on both release and master branches) |

## GitHub Actions Workflows

The CI/CD pipeline consists of several interconnected workflows that automate building, testing, releasing, and merging.

### build.yml — Build and Deploy

```mermaid
flowchart TD
    A[Push on develop or PR on develop/master/increment/release] --> B{Branch type?}
    B -->|master, release/*| C[Set version from pom.xml<br/>without -SNAPSHOT]
    B -->|develop, increment/*| D[Set version as<br/>major.minor.qualifier.date_commitId_branch]
    C --> E[Build and deploy to Nexus]
    D --> E
    E --> F[Create git tag v-version]
    F --> G{Branch type?}
    G -->|increment/*, release/*| H[Create merge-pr/version tag]
    H --> I[Trigger merge-pr-tagged.yml]
    G -->|develop| J[Build changelog]
    J --> K[Create GitHub prerelease]
```

### merge-pr-tagged.yml — Auto-merge PRs

```mermaid
flowchart TD
    A[Push on merge-pr/* tag] --> B[Extract version from tag]
    B --> C{Version format?}
    C -->|major.minor.qualifier| D[Merge PR to master]
    D --> E[Trigger create-release-on-master.yml]
    C -->|other| F[Squash PR to develop]
    F --> G[Trigger build.yml]
    B --> H[Delete merge-pr/version tag]
```

### create-release-on-master.yml — Final Release

```mermaid
flowchart TD
    A[Push on master branch] --> B[Get version from tag]
    B --> C[Build changelog]
    C --> D[Create GitHub release with changelog]
```

### release.yml — Manual Release Trigger

```mermaid
flowchart TD
    A[Manual trigger with version] --> B{Given version?}
    B -->|auto| C[Read release version from pom.xml<br/>without -SNAPSHOT]
    B -->|specific| D[Use given version]
    C --> E[Set next version = qualifier + 1]
    D --> E
    E --> F[Create PR on master with release version]
    E --> G[Create PR on develop with next version]
    F --> H[Trigger build.yml]
    G --> I[Trigger build.yml]
```

### Workflow Interaction Overview

```mermaid
graph LR
    build[build.yml] -->|creates merge-pr tag| merge[merge-pr-tagged.yml]
    merge -->|merges to master| release_master[create-release-on-master.yml]
    merge -->|squashes to develop| build
    manual[release.yml<br/>manual trigger] -->|creates PRs| build
```

## Development Rules

> **Important:** There is no commit without a JIRA ticket number. Every pull request and commit must include `JNG-xxx`.

Issue tracking is managed via [JIRA](https://blackbelt.atlassian.net/jira/dashboards).
