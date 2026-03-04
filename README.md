# judo-tatami-util

[![Build](https://github.com/BlackBeltTechnology/judo-tatami-util/actions/workflows/build.yml/badge.svg?branch=develop)](https://github.com/BlackBeltTechnology/judo-tatami-util/actions/workflows/build.yml)

## Introduction

**judo-tatami-util** is a Java utility library that provides helpers for managing model transformation traces produced by [Epsilon ETL](https://eclipse.dev/epsilon/doc/etl/) (Epsilon Transformation Language). It wraps the core trace-handling functionality from [judo-tatami-core](https://github.com/BlackBeltTechnology/judo-tatami-core) behind a simplified facade.

The primary use case is extracting source-to-target object mappings from ETL execution contexts and converting them into URI-based pseudo trace models that can be persisted and resolved later. This module is consumed by other JUDO modules whose names contain "tatami".

## Context

This project is a building block of the [judo-community](https://github.com/BlackBeltTechnology/judo-community) aggregator project. To understand how this module fits into the broader JUDO ecosystem, please check the corresponding documentation there.

## Architecture

The library contains a single public class — `TransformationTraceExtractor` — with static methods that delegate to `TransformationTraceLoader` from judo-tatami-core.

```mermaid
classDiagram
    class TransformationTraceExtractor {
        +resolveTransformationTraceAsEObjectMap(List~EObject~, List~ResourceSet~) Map
        +getTransformationTraceFromEtlExecutionContext(String, EtlExecutionContext) List~EObject~
        +getTraceEObjectMapFromEtlExecutionContext(EtlExecutionContext) Map
        +createTraceResourceSet(String) ResourceSet
        +createTraceResourceSet(String, URIHandler) ResourceSet
        +createTraceModelResourceFromEObjectMap(Map, String, URI, URIHandler) Resource
        +createTraceModelResourceFromTraceList(List~EObject~, String, URI, URIHandler) Resource
        +createTraceModelResource(String, URI, URIHandler) Resource
    }

    class TransformationTraceLoader {
        «judo-tatami-core»
    }

    TransformationTraceExtractor ..> TransformationTraceLoader : delegates to
    TransformationTraceExtractor ..> EtlExecutionContext : extracts traces from
    TransformationTraceExtractor ..> ResourceSet : creates and uses
```

### Trace Model Structure

Traces are represented as a pseudo EMF metamodel created at runtime. Each `Trace` instance maps one source URI to multiple target URIs:

```mermaid
classDiagram
    class Trace {
        +sourceUri : EString
        +targetUri : EString [0..*]
    }
    note for Trace "Pseudo EPackage created at runtime\nnsURI: http:///www.blackbelt.hu/meta/trasformation/trace/{namespace}"
```

### Dependency Graph

```mermaid
graph LR
    subgraph External
        EMF[Eclipse EMF<br/>EObject, Resource, URI]
        Epsilon[Epsilon Runtime<br/>ETL execution]
        OSGi[OSGi Framework<br/>bundle packaging]
        Guava[Google Guava<br/>ImmutableMap]
    end
    subgraph JUDO
        Core[judo-tatami-core<br/>TransformationTraceLoader]
    end
    subgraph This Module
        Util[judo-tatami-util<br/>TransformationTraceExtractor]
    end
    Util --> Core
    Util --> EMF
    Util --> Epsilon
    Util --> Guava
    Util -.-> OSGi
    Core --> EMF
```

## Build

```sh
# Full build
./mvnw clean install

# Run tests
./mvnw clean test

# Run a single test
./mvnw test -Dtest=ClassName#methodName
```

## Contributing

Everyone is welcome to contribute to JUDO! Please read the [CONTRIBUTING](CONTRIBUTING.md) guide for details.

## License

This project is licensed under the [Eclipse Public License - v 2.0](https://www.eclipse.org/legal/epl-2.0/).
