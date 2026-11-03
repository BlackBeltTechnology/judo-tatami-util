# `src/main/java/hu/blackbelt/judo/tatami/util` — the module's whole public surface: the Epsilon-free trace facade

| File | Purpose |
|---|---|
| `TransformationTraceExtractor.java` | Epsilon-free static facade; every public method delegates to `TransformationTraceLoader` (judo-tatami-core). Converts trace maps into pseudo-trace-model `Resource`s and resolves stored URIs back to `EObject`s. The 2 ETL-context methods moved to `judo-tatami-util-etl` `EtlTransformationTraceExtractor`. Trace entries hold URI strings only, so resolution needs `ResourceSet`s carrying the same URIs. → see `TransformationTraceExtractor.java.AGENTS.md`. See change: split-etl-artifacts. |
