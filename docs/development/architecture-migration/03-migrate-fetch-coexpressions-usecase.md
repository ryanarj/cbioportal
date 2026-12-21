# Spec 03: Migrate `FetchCoExpressionsUseCase` off Legacy Services

- **Status:** Ready
- **Prerequisites:** [Spec 01](01-decouple-coexpression-result.md) (allowlist edit requires PR #12547 to be merged first)
- **Allowlist Delta:** `DOMAIN_TO_LEGACY_SERVICE_ALLOWLIST` — remove:
  - `org.cbioportal.domain.coexpression.usecase.FetchCoExpressionsUseCase`
- **Estimated Size:** Medium (~133 lines in use case + repository adapters/tests)
- **Risk:** Low–Medium

## Goal
Replace legacy `MolecularProfileService`, `SampleListRepository`, and `GeneService` dependencies in `FetchCoExpressionsUseCase` with domain repository interfaces.

## Non-Goals
- Do **not** alter co-expression correlation math, p-value calculation (`TDistribution`), or `CoExpression` output fields.
- Do **not** change `ColumnStoreCoExpressionController` REST contract or `@PreAuthorize`.
- Do **not** remove `org.cbioportal.legacy.service.exception.*` imports (excluded by `CleanArchitectureArchTest`).

## Scope (Read Before Editing)
- `src/main/java/org/cbioportal/domain/coexpression/usecase/FetchCoExpressionsUseCase.java`
- `src/test/java/org/cbioportal/domain/coexpression/usecase/FetchCoExpressionsUseCaseTest.java`
- Existing domain repositories under `src/main/java/org/cbioportal/domain/` for molecular profiles, sample lists, and genes (verify what already exists before creating new interfaces)

## Current Violation
`FetchCoExpressionsUseCase` imports:
- `org.cbioportal.legacy.persistence.SampleListRepository`
- `org.cbioportal.legacy.service.GeneService`
- `org.cbioportal.legacy.service.MolecularProfileService`

## Target Layer Contract
- `FetchCoExpressionsUseCase` depends only on `domain` repository interfaces (and `domain.coexpression.model.CoExpressionResult` after Spec 01).
- Reuse existing domain repositories where available; only add minimal read methods where missing.
- Keep `execute(String, String, Integer, String, Double)` signature and thrown exceptions (`GeneNotFoundException`, `GeneWithMultipleEntrezIdsException`, `MolecularProfileNotFoundException`) unchanged.

## Security & Compatibility Invariants
- [ ] Identical handling of `sampleListId == null`, empty sample lists, missing profiles, and duplicate gene symbols.
- [ ] Any new ClickHouse SQL query includes a study-filter predicate (`AllClickhouseMappersStudyFilterArchTest`).
- [ ] Identical rounding/correlation results in `FetchCoExpressionsUseCaseTest`.

## Agent Checklist
- Read `AGENTS.md` and every file in `Scope` before editing.
- Verify all callers of `FetchCoExpressionsUseCase` constructor in `src/main` and `src/test`.
- Keep formatting compliant with Spotless.

## Verification Gate
```bash
mvn spotless:check
mvn test -Dtest=FetchCoExpressionsUseCaseTest,ColumnStoreCoExpressionControllerTest,AllClickhouseMappersStudyFilterArchTest
```
*(Include `CleanArchitectureArchTest` if PR #12547 is merged on the base branch.)*
