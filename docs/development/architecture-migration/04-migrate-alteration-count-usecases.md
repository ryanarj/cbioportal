# Spec 04: Migrate Alteration Count Use Cases off Legacy Services

- **Status:** Ready
- **Prerequisites:** None (allowlist edit requires PR #12547 to be merged first)
- **Allowlist Delta:** `DOMAIN_TO_LEGACY_SERVICE_ALLOWLIST` — remove:
  - `org.cbioportal.domain.alteration.usecase.GetAlterationCountByGeneUseCase`
  - `org.cbioportal.domain.alteration.usecase.GetCnaAlterationCountByGeneUseCase`
- **Estimated Size:** Medium (~320 lines across 2 use cases + repository/tests)
- **Risk:** Medium

## Goal
Replace legacy `SignificantlyMutatedGeneService` and `SignificantCopyNumberRegionService` dependencies in `GetAlterationCountByGeneUseCase` and `GetCnaAlterationCountByGeneUseCase` with domain repository interfaces.

## Non-Goals
- Do **not** modify alteration count calculation semantics or enrichment scoring.
- Do **not** remove `org.cbioportal.legacy.service.exception.StudyNotFoundException` or `org.cbioportal.legacy.service.util.AlterationCountServiceUtil` (both packages are explicitly excluded from the legacy-dependency rule in `CleanArchitectureArchTest`).

## Scope (Read Before Editing)
- `src/main/java/org/cbioportal/domain/alteration/usecase/GetAlterationCountByGeneUseCase.java`
- `src/main/java/org/cbioportal/domain/alteration/usecase/GetCnaAlterationCountByGeneUseCase.java`
- Corresponding tests under `src/test/java/org/cbioportal/domain/alteration/usecase/`
- Existing domain/ClickHouse repositories under `src/main/java/org/cbioportal/domain/alteration/` and `src/main/java/org/cbioportal/infrastructure/repository/clickhouse/alteration/`

## Current Violation
- `GetAlterationCountByGeneUseCase` imports `org.cbioportal.legacy.service.SignificantlyMutatedGeneService`
- `GetCnaAlterationCountByGeneUseCase` imports `org.cbioportal.legacy.service.SignificantCopyNumberRegionService`

## Target Layer Contract
- Introduce minimal domain repository interface methods (or reuse existing ones) for retrieving significantly mutated genes and significant copy number regions scoped by study.
- Implement adapters in `org.cbioportal.infrastructure.repository.clickhouse.*` using existing ClickHouse SQL patterns.
- Preserve existing `execute(...)` signatures and thrown exceptions.

## Security & Compatibility Invariants
- [ ] Any new ClickHouse SQL mapper query includes a study-filter predicate (`AllClickhouseMappersStudyFilterArchTest`).
- [ ] Identical alteration counts and ordering for existing test fixtures.
- [ ] No changes to REST controller `@PreAuthorize` checks.

## Agent Checklist
- Read `AGENTS.md` and every file in `Scope` before editing.
- If a sub-task grows beyond ~350 lines, split into two PRs (one per use case).
- Keep formatting compliant with Spotless.

## Verification Gate
```bash
mvn spotless:check
mvn test -Dtest=GetAlterationCountByGeneUseCaseTest,GetCnaAlterationCountByGeneUseCaseTest,AllClickhouseMappersStudyFilterArchTest
```
*(Include `CleanArchitectureArchTest` if PR #12547 is merged on the base branch.)*
