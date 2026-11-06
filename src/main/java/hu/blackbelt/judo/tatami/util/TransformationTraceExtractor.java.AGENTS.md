# `TransformationTraceExtractor.java`

`@Slf4j` static class, never instantiated, holding no state. It is the only type this
bundle exports (`Export-Package: hu.blackbelt.judo.tatami.util.*`). Epsilon-free: every
public operation is a thin delegation to `TransformationTraceLoader` in judo-tatami-core.
The two Epsilon-context methods (`getTransformationTraceFromEtlExecutionContext(String, EtlExecutionContext)`
and `getTraceEObjectMapFromEtlExecutionContext`) moved verbatim to
`hu.blackbelt.judo.tatami.util.etl.EtlTransformationTraceExtractor` (`judo-tatami-util-etl`).

**Exports**

| Method | Behaviour |
|---|---|
| `resolveTransformationTraceAsEObjectMap(List<EObject> traceEntries, List<ResourceSet> resourcesToResolve)` | Resolves stored `trace:Trace` entries back to a source `EObject` → target `EObject` list map. Delegates to `TransformationTraceLoader`. |
| `getTransformationTraceFromEtlExecutionContext(String nameSpace, Map<EObject, List<EObject>> traceEObjectMap)` | Overload converting an already-built map into `trace:Trace` entries via `TransformationTraceLoader.getTransformationTraceFromTraceMap`. |
| `createTraceResourceSet(String nameSpace)` / `createTraceResourceSet(String nameSpace, URIHandler uriHandler)` | Builds a `ResourceSet` with the pseudo trace `EPackage` registered for that namespace. The one-arg form passes a null `URIHandler`. |
| `createTraceModelResourceFromEObjectMap(Map<EObject, List<EObject>>, String nameSpace, URI modelUri, URIHandler)` | Converts a live `EObject` map to a persistable trace `Resource` at `modelUri`. |
| `createTraceModelResourceFromTraceList(List<EObject> trace, String nameSpace, URI modelUri, URIHandler)` | Same, starting from already-built `trace:Trace` entries. |
| `createTraceModelResource(String nameSpace, URI modelUri, URIHandler)` | Creates the empty trace `Resource` for manual population — `createTraceResourceSet(nameSpace, uriHandler).createResource(modelUri)`. |

**Contracts a caller can violate**

- The trace metamodel is a *pseudo* Ecore package built at runtime, not loaded from a
  `.ecore` file. Its `nsURI` is `http:///www.blackbelt.hu/meta/trasformation/trace/{nameSpace}`
  (spelling `trasformation` is part of the URI — do not "fix" it). Passing a different
  `nameSpace` on write than on read yields an unresolvable model.
- `trace:Trace` stores `sourceUri` plus repeated `targetUri` as `EString`s derived from each
  `EObject`'s `Resource` URI. Resolution therefore only succeeds when the `ResourceSet`s
  handed to `resolveTransformationTraceAsEObjectMap` contain resources loaded under those
  exact URIs, or when a `URIHandler` bridges the virtual ones.
- Contracts of the moved ETL extraction (drops non-`EObject` sources/targets, merges duplicate
  sources by concatenating target lists, rethrows `ScriptExecutionException` as
  `IllegalStateException`) now apply to `EtlTransformationTraceExtractor`, not here.

**Change history**

- Trace logic itself lives in judo-tatami-core; behavioural fixes belong there, not here.
- `openspec/changes/split-etl-artifacts` split this class: `judo-tatami-util` imports no Epsilon type;
  the Epsilon-bound half moved to `judo-tatami-util-etl`. See change: split-etl-artifacts
