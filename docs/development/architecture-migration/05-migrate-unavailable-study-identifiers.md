# Spec 05: Migrate `UnavailableStudyIdentifiers` off Legacy `StudyMapper`

- **Status:** Ready
- **Prerequisites:** None (allowlist edit requires PR #12547 to be merged first)
- **Allowlist Delta:** `APPLICATION_REST_TO_LEGACY_SERVICE_ALLOWLIST` — remove:
  - `org.cbioportal.application.rest.availability.UnavailableStudyIdentifiers`
- **Estimated Size:** Small (~86 lines)
- **Risk:** Low

## Goal
Replace the direct legacy `org.cbioportal.legacy.persistence.mybatis.StudyMapper` dependency in `UnavailableStudyIdentifiers` with a domain repository method (e.g., on `CancerStudyRepository` / `GetCancerStudyMetadataUseCase`).

## Non-Goals
- Do **not** alter study-availability filtering behavior or authorization semantics.
- Do **not** migrate `ColumnStoreSampleController` or `ColumnarStoreStudyViewController` in this PR.

## Scope (Read Before Editing)
- `src/main/java/org/cbioportal/application/rest/availability/UnavailableStudyIdentifiers.java`
- Existing callers and tests of `UnavailableStudyIdentifiers` (grep `UnavailableStudyIdentifiers` across `src/`)
- Existing domain/ClickHouse study repositories under `src/main/java/org/cbioportal/domain/cancerstudy/` and `src/main/java/org/cbioportal/infrastructure/repository/clickhouse/cancerstudy/`

## Current Violation
`UnavailableStudyIdentifiers` imports:
- `org.cbioportal.legacy.persistence.mybatis.StudyMapper`

## Target Layer Contract
- `UnavailableStudyIdentifiers` delegates to a `domain` repository interface or use case instead of `StudyMapper`.
- Keep all public methods, return types, and caching behavior identical.

## Security & Compatibility Invariants
- [ ] Study-availability results are strictly identical (no study IDs exposed that were previously unavailable, and vice versa).
- [ ] Any new ClickHouse SQL query complies with `AllClickhouseMappersStudyFilterArchTest` (or uses an existing audited query).
- [ ] No changes to `@PreAuthorize` or `@PostFilter` annotations.

## Agent Checklist
- Read `AGENTS.md` and every file in `Scope` before editing.
- Search all callers of `UnavailableStudyIdentifiers` across `src/main` and `src/test`.
- Keep formatting compliant with Spotless.

## Verification Gate
```bash
mvn spotless:check
mvn test -Dtest="*UnavailableStudyIdentifiers*","*CancerStudy*",AllClickhouseMappersStudyFilterArchTest
```
*(Include `CleanArchitectureArchTest` if PR #12547 is merged on the base branch.)*
