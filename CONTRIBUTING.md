# Contributing to JUDO

## Development Environment

Please make sure your development environment complies with the requirements discussed in the parent project's [CONTRIBUTING](https://github.com/BlackBeltTechnology/judo-community/blob/develop/CONTRIBUTING.adoc) guide.

**Required:**
- Java 21 JDK
- Maven 3.9.4+

## Code Structure

This project follows a standard Maven Java project structure:

| Directory | Purpose |
|-----------|---------|
| `src/main/java` | Production source code |
| `src/test/java` | Test source code |

The project is a single Maven module (no submodules) packaged as an OSGi bundle.

## Submission Guidelines

### Submitting an Issue

Before submitting an issue, please search the [issue tracker](https://github.com/BlackBeltTechnology/judo-tatami-util/issues) first — your problem may already have been resolved or discussed.

To help us reproduce and fix bugs quickly, please provide:
- Output of `java -version` and `mvn -version`
- `pom.xml` or `.flattened-pom.xml` (when applicable)
- A minimal reproduction case that demonstrates the failure

You can file new issues using the [issue form](https://github.com/BlackBeltTechnology/judo-tatami-util/issues/new/choose).

### Submitting a PR

This project follows [GitHub's standard forking model](https://guides.github.com/activities/forking/). Please fork the project to submit pull requests.

> **Important:** Every commit must reference a JIRA ticket number (`JNG-xxx`).

## Commands

```sh
# Run tests
./mvnw clean test

# Full build
./mvnw clean install
```
