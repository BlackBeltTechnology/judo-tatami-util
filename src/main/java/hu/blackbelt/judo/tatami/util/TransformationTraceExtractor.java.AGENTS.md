# `TransformationTraceExtractor.java`

`@Slf4j` static class, never instantiated, holding no state. It is the only type this
bundle exports (`Export-Package: hu.blackbelt.judo.tatami.util.*`). Six of its seven
public operations are thin delegations to `TransformationTraceLoader` in
judo-tatami-core; only the ETL extraction has a body here.

**Exports**

| Method | Behaviour |
|---|---|
| `resolveTransformationTraceAsEObjectMap(List<EObject> traceEntries, List<ResourceSet> resourcesToResolve)` | Resolves stored `trace:Trace` entries back to a source `EObject` → target `EObject` list map. Delegates to `TransformationTraceLoader`. |
| `getTransformationTraceFromEtlExecutionContext(String nameSpace, EtlExecutionContext ctx)` | Convenience path: extracts the map from the context, then converts it to `trace:Trace` entries under `nameSpace`. |
| `getTransformationTraceFromEtlExecutionContext(String nameSpace, Map<EObject, List<EObject>> traceEObjectMap)` | Overload converting an already-built map into `trace:Trace` entries via `TransformationTraceLoader.getTransformationTraceFromTraceMap`. |
| `getTraceEObjectMapFromEtlExecutionContext(EtlExecutionContext ctx)` | The only non-delegating body. Casts `ctx.getModule(ImmutableMap.of())` to `EtlModule`, reads `getContext().getTransformationTrace()`, and streams `getTransformations()`. |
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
- `getTraceEObjectMapFromEtlExecutionContext` silently drops transformations whose source is
  not an `EObject` and targets that are not `EObject`s — a trace over non-model values comes
  back empty rather than failing.
- Duplicate sources are merged, not overwritten: the `Collectors.toMap` merge function
  concatenates both target lists.
- `ScriptExecutionException` from `ctx.getModule(...)` is treated as impossible and rethrown
  as `IllegalStateException("It is a serious bug. In theory it can never happen.")`. Seeing
  it means the context was not an already-executed ETL module.

**Change history**

- Trace logic itself lives in judo-tatami-core; behavioural fixes belong there, not here.
- `openspec/changes/split-etl-artifacts` plans to split this class so `judo-tatami-util`
  imports no Epsilon type — `getTraceEObjectMapFromEtlExecutionContext` is the Epsilon-bound
  half that would move to `judo-tatami-util-etl`.
