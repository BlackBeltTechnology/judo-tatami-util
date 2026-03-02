# transformation-trace Specification

## Purpose

Provides utilities for extracting, converting, and resolving EMF model transformation traces from Epsilon ETL execution contexts. Acts as a facade over `TransformationTraceLoader` from judo-tatami-core.

## Architecture

The module contains a single public class `TransformationTraceExtractor` with all-static methods organized into three functional areas:

- **Trace Extraction** — extracting EObject maps and trace entries from `EtlExecutionContext`
- **Trace Persistence** — creating `ResourceSet` and `Resource` instances for pseudo trace models
- **Trace Resolution** — resolving URI-based trace entries back to EObject instances

The pseudo trace metamodel is created at runtime with a `Trace` EClass containing:
- `sourceUri` (EString) — URI of the source EObject
- `targetUri` (EString, 0..*) — URIs of the target EObjects

The namespace URI follows the pattern `http:///www.blackbelt.hu/meta/trasformation/trace/{namespace}`.

## Requirements

### Requirement: Extract trace map from ETL execution context

The system SHALL extract a flattened `Map<EObject, List<EObject>>` from an Epsilon `EtlExecutionContext` representing all source-to-target transformation mappings.

#### Scenario: Successful extraction from completed ETL execution
- **GIVEN** an `EtlExecutionContext` that has completed an ETL transformation
- **WHEN** `getTraceEObjectMapFromEtlExecutionContext(etlExecutionContext)` is called
- **THEN** a map is returned where each key is a source `EObject` and each value is the list of target `EObject` instances produced from that source

#### Scenario: Duplicate source entries are merged
- **GIVEN** an ETL execution where the same source EObject appears in multiple transformation rules
- **WHEN** `getTraceEObjectMapFromEtlExecutionContext(etlExecutionContext)` is called
- **THEN** the target lists from all rules for the same source are concatenated into a single list

#### Scenario: Non-EObject sources are filtered out
- **GIVEN** an ETL execution where some transformation sources are not EObject instances
- **WHEN** `getTraceEObjectMapFromEtlExecutionContext(etlExecutionContext)` is called
- **THEN** only transformations with EObject sources are included in the result map

### Requirement: Convert trace map to URI-based trace entries

The system SHALL convert a physical `Map<EObject, List<EObject>>` into a list of pseudo `Trace` EObject entries where source and target references are stored as URI strings.

#### Scenario: Conversion with namespace
- **GIVEN** a trace EObject map and a namespace string (e.g., `"psm2asm"`)
- **WHEN** `getTransformationTraceFromEtlExecutionContext(nameSpace, traceEObjectMap)` is called
- **THEN** a list of `Trace` EObjects is returned, each containing `sourceUri` and `targetUri` attributes derived from the EObjects' resource URIs

### Requirement: Create trace ResourceSet

The system SHALL create an EMF `ResourceSet` configured with the pseudo trace metamodel registered for a given namespace.

#### Scenario: ResourceSet without URIHandler
- **GIVEN** a namespace string
- **WHEN** `createTraceResourceSet(nameSpace)` is called
- **THEN** a `ResourceSet` is returned with the pseudo trace `EPackage` registered for the namespace

#### Scenario: ResourceSet with URIHandler
- **GIVEN** a namespace string and a custom `URIHandler`
- **WHEN** `createTraceResourceSet(nameSpace, uriHandler)` is called
- **THEN** a `ResourceSet` is returned with both the trace metamodel registered and the URIHandler installed for virtual URI resolution

### Requirement: Create trace model Resource from EObject map

The system SHALL persist a trace EObject map into an EMF `Resource` as a pseudo trace model.

#### Scenario: Persist trace from EObject map
- **GIVEN** a trace EObject map, a namespace, a model URI, and an optional URIHandler
- **WHEN** `createTraceModelResourceFromEObjectMap(traceEObjectMap, nameSpace, modelUri, uriHandler)` is called
- **THEN** a `Resource` is returned containing `Trace` entries with URI-serialized source and target references

### Requirement: Create trace model Resource from trace list

The system SHALL persist pre-computed trace entries into an EMF `Resource`.

#### Scenario: Persist trace from entry list
- **GIVEN** a list of `Trace` EObjects, a namespace, a model URI, and an optional URIHandler
- **WHEN** `createTraceModelResourceFromTraceList(trace, nameSpace, modelUri, uriHandler)` is called
- **THEN** a `Resource` is returned containing the provided trace entries

### Requirement: Create empty trace model Resource

The system SHALL create an empty EMF `Resource` configured for the pseudo trace metamodel, ready for manual population.

#### Scenario: Create empty resource
- **GIVEN** a namespace, a model URI, and an optional URIHandler
- **WHEN** `createTraceModelResource(nameSpace, modelUri, uriHandler)` is called
- **THEN** an empty `Resource` is returned, created from a properly configured trace `ResourceSet`

### Requirement: Resolve trace entries to EObjects

The system SHALL resolve URI-based trace entries back to physical `EObject` instances using provided `ResourceSet` instances.

#### Scenario: Resolve with matching ResourceSets
- **GIVEN** a list of `Trace` EObjects with URI references and one or more `ResourceSet` instances containing the referenced models
- **WHEN** `resolveTransformationTraceAsEObjectMap(traceEntries, resourcesToResolve)` is called
- **THEN** a `Map<EObject, List<EObject>>` is returned with resolved source and target EObject instances
