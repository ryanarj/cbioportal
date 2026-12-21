# Spec NN: <Short Title>

- **Status:** Draft | Ready | In Progress | Merged
- **Prerequisites:** None | Spec XX | PR #XXXX
- **Allowlist Delta:** `<ALLOWLIST_NAME>` — remove `<ClassName>` (or `None`)
- **Estimated Size:** Small (<150 LOC) | Medium (150–400 LOC) | Large (split before starting)
- **Risk:** Low | Medium | High

## Goal
One sentence describing the boundary cleanup or migration this PR performs.

## Non-Goals
Explicitly list related cleanups, refactors, or other specs that MUST stay out of this PR.

## Scope (Read Before Editing)
List every production and test file expected to be read or modified:
- `src/main/java/...`
- `src/main/resources/...`
- `src/test/java/...`

## Current Violation
Exact imports/dependencies causing the architectural coupling (copied from the source files).

## Target Layer Contract
Describe where types/interfaces move or what repository/use-case methods replace the legacy dependency:
- Package placement (`domain`, `infrastructure`, `application.rest`)
- Method signatures and return types
- Exception types thrown

## Security & Compatibility Invariants
- [ ] HTTP paths, methods, status codes, and JSON payloads unchanged (or explicitly documented).
- [ ] `@PreAuthorize` annotations preserved (no new exceptions added to `EndpointAuthorizationArchTest`).
- [ ] ClickHouse mappers under `src/main/resources/mappers/clickhouse/` retain study-filter predicates (`AllClickhouseMappersStudyFilterArchTest`).
- [ ] Interceptors (`UniqueKeyInterceptor`, `InvolvedCancerStudyExtractorInterceptor`), caching (`@Cacheable`), and exception handling unchanged.

## Agent Checklist
- Read `AGENTS.md` and every file in `Scope` before editing.
- Keep formatting compliant with Spotless (`mvn spotless:check`).
- Do not modify unrelated files or disable tests/ArchUnit rules.
- If `CleanArchitectureArchTest` is present on the target branch, remove the allowlist entry in the same PR.

## Verification Gate
```bash
mvn spotless:check
mvn test -Dtest=<TargetedUnitTests>,<RelevantArchTests>
```
If Maven or Docker is unavailable locally, note that explicitly in the PR description and verify via CI.
