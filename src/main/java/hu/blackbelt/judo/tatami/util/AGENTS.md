# `src/main/java/hu/blackbelt/judo/tatami/util` — the module's whole public surface: the ETL trace facade

| File | Purpose |
|---|---|
| `TransformationTraceExtractor.java` | Static facade carrying every public method this bundle exports; each one delegates to `TransformationTraceLoader` (judo-tatami-core) except the Epsilon-touching extractor. Turns an `EtlExecutionContext` into a source→targets `EObject` map, converts that map into pseudo-trace-model `Resource`s, and resolves stored URIs back to `EObject`s. Trace entries hold URI strings only, so resolution fails unless callers pass `ResourceSet`s carrying the same URIs. → see `TransformationTraceExtractor.java.AGENTS.md` |
