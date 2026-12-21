# Spec 01: Decouple `CoExpressionResult` from `infrastructure`

- **Status:** Ready
- **Prerequisites:** None (allowlist edit requires PR #12547 to be merged first)
- **Allowlist Delta:** `DOMAIN_TO_INFRASTRUCTURE_ALLOWLIST` — remove both entries (2 → 0):
  - `org.cbioportal.domain.coexpression.repository.CoExpressionRepository`
  - `org.cbioportal.domain.coexpression.usecase.FetchCoExpressionsUseCase`
- **Estimated Size:** Small (~20 lines of package/import changes)
- **Risk:** Low

## Goal
Move `CoExpressionResult` out of `org.cbioportal.infrastructure.repository.clickhouse.coexpression` into `org.cbioportal.domain.coexpression.model` so the `domain` layer no longer depends on `infrastructure`.

## Non-Goals
- Do **not** migrate `FetchCoExpressionsUseCase` off legacy `MolecularProfileService`, `SampleListRepository`, or `GeneService` (covered by [Spec 03](03-migrate-fetch-coexpressions-usecase.md)).
- Do **not** change SQL in `ClickhouseCoExpressionMapper.xml` or REST response payloads.

## Scope (Read Before Editing)
- `src/main/java/org/cbioportal/infrastructure/repository/clickhouse/coexpression/CoExpressionResult.java` (move)
- `src/main/java/org/cbioportal/infrastructure/repository/clickhouse/coexpression/ClickhouseCoExpressionMapper.java`
- `src/main/java/org/cbioportal/infrastructure/repository/clickhouse/coexpression/ClickhouseCoExpressionRepository.java`
- `src/main/resources/mappers/clickhouse/coexpression/ClickhouseCoExpressionMapper.xml` (update `resultType` if present)
- `src/main/java/org/cbioportal/domain/coexpression/repository/CoExpressionRepository.java`
- `src/main/java/org/cbioportal/domain/coexpression/usecase/FetchCoExpressionsUseCase.java`
- `src/test/java/org/cbioportal/infrastructure/repository/clickhouse/coexpression/ClickhouseCoExpressionMapperTest.java`
- `src/test/java/org/cbioportal/domain/coexpression/usecase/FetchCoExpressionsUseCaseTest.java`

## Current Violation
Both domain classes directly import an `infrastructure` class:
- `CoExpressionRepository` imports `org.cbioportal.infrastructure.repository.clickhouse.coexpression.CoExpressionResult`
- `FetchCoExpressionsUseCase` imports `org.cbioportal.infrastructure.repository.clickhouse.coexpression.CoExpressionResult`

## Target Layer Contract
- New FQN: `org.cbioportal.domain.coexpression.model.CoExpressionResult`
- Keep all fields, constructors, getters, and setters identical (pure package move).
- Update all imports and MyBatis `resultType` references to the new FQN.

## Security & Compatibility Invariants
- [ ] No SQL predicate changes in `ClickhouseCoExpressionMapper.xml`.
- [ ] `AllClickhouseMappersStudyFilterArchTest` remains green.
- [ ] `CoExpressionResult` field names and types unchanged.
- [ ] No remaining references to `org.cbioportal.infrastructure.repository.clickhouse.coexpression.CoExpressionResult`.

## Agent Checklist
- Read `AGENTS.md` and every file in `Scope` before editing.
- Grep the entire repo for `CoExpressionResult` (including XML mappers) before committing.
- Keep formatting compliant with Spotless.
- Once PR #12547 is merged, remove both entries from `DOMAIN_TO_INFRASTRUCTURE_ALLOWLIST` in `CleanArchitectureArchTest`.

## Verification Gate
```bash
mvn spotless:check
mvn test -Dtest=ClickhouseCoExpressionMapperTest,FetchCoExpressionsUseCaseTest,AllClickhouseMappersStudyFilterArchTest
```
*(Include `CleanArchitectureArchTest` if PR #12547 is merged on the base branch.)*
