# Architecture Migration Specs (Spec-Driven Development)

This directory contains **LLM-agnostic, human-readable specifications** for incrementally migrating cBioPortal's backend toward Clean Architecture boundaries (`application` → `domain` ← `infrastructure`), one small PR at a time.

Any contributor — human or AI coding agent (Claude, ChatGPT, Codex, Cursor, Gemini, Copilot, etc.) — can pick up a single spec, implement it, and verify it against cBioPortal's automated guardrails.

---

## Why Spec-Driven Development (SDD)?

cBioPortal already enforces key architectural and security rules automatically in tests:

- **Layer boundaries:** `CleanArchitectureArchTest` *(proposed in PR #12547)* — blocks new `domain` → `application`/`infrastructure`/`legacy` and `application.rest` → `legacy` dependencies, and fails on stale allowlist entries.
- **Endpoint authorization:** `EndpointAuthorizationArchTest` — enforces `@PreAuthorize` on REST endpoints.
- **ClickHouse study filtering:** `AllClickhouseMappersStudyFilterArchTest` — enforces a `cancer_study_identifier` / `cancer_study_id` / `study_id` scoping predicate in every ClickHouse XML mapper statement.
- **Repository rules:** See [`AGENTS.md`](../../../AGENTS.md) at the repository root.

Writing a short, explicit spec **before** editing code keeps each PR small, reviewable, and safe to execute with any tool.

---

## How to Pick Up a Spec (Humans & AI Agents)

1. **Read [`AGENTS.md`](../../../AGENTS.md) and the chosen spec file completely.**
2. **Inspect every file listed under `Scope` before making edits.** Do not assume method signatures or table schemas.
3. **Stick strictly to 1 spec per PR.** Avoid drive-by refactors, reformatting unrelated files, or fixing items listed under `Non-Goals`.
4. **Preserve all invariants:**
   - Do not remove or weaken `@PreAuthorize` annotations.
   - Do not omit study-filter predicates in ClickHouse XML mappers under `src/main/resources/mappers/clickhouse/`.
   - Preserve HTTP paths, status codes, JSON field names (e.g. `@JsonProperty`), interceptors, and exception types unless the spec explicitly changes them.
5. **Update the allowlist delta:** Once PR #12547 is merged, remove the migrated class name(s) from `CleanArchitectureArchTest`.
6. **Be honest about verification:** Run every command in the spec's `Verification Gate`. If a tool (such as `mvn` or Docker) is unavailable in your environment, say so explicitly in the PR description and rely on CI.

---

## Copy-Paste Prompt Starter (LLM-Agnostic)

```text
Follow AGENTS.md and implement the spec in:
docs/development/architecture-migration/<SPEC-FILE>.md

Rules:
- Read every file listed in Scope before making edits.
- Respect Non-Goals and Invariants strictly.
- Keep the diff minimal and formatted to Spotless rules (Google Java Format, 2-space indent, 100-char line limit).
- Run the commands in Verification Gate; if any cannot be run locally, report that explicitly.
```

---

## Migration Specs

| # | Spec | Target Allowlist / Area | Size | Risk | Prerequisite | Status |
|---|---|---|---|---|---|---|
| 01 | [Decouple `CoExpressionResult` from `infrastructure`](01-decouple-coexpression-result.md) | `DOMAIN_TO_INFRASTRUCTURE_ALLOWLIST` (2 → 0) | Small | Low | None | Ready |
| 02 | [Migrate 5 sample use cases off legacy services](02-migrate-sample-usecases.md) | `DOMAIN_TO_LEGACY_SERVICE_ALLOWLIST` (5 of 8) | Small | Low | None | Ready |
| 03 | [Migrate `FetchCoExpressionsUseCase` off legacy services](03-migrate-fetch-coexpressions-usecase.md) | `DOMAIN_TO_LEGACY_SERVICE_ALLOWLIST` (1 of 8) | Medium | Low–Med | Spec 01 | Ready |
| 04 | [Migrate alteration count use cases off legacy services](04-migrate-alteration-count-usecases.md) | `DOMAIN_TO_LEGACY_SERVICE_ALLOWLIST` (2 of 8) | Medium | Medium | None | Ready |
| 05 | [Migrate `UnavailableStudyIdentifiers` off legacy `StudyMapper`](05-migrate-unavailable-study-identifiers.md) | `APPLICATION_REST_TO_LEGACY_SERVICE_ALLOWLIST` (1 of 3) | Small | Low | None | Ready |

### Future Spec Candidates (Not Yet Written)
- **06:** Remove / relocate remaining `@Deprecated(forRemoval = true)` classes under `org.cbioportal.legacy` (after decoupling `CustomDataFilterUtil` and `NewClinicalDataBinUtil` from `org.cbioportal.infrastructure.service.BasicDataBinner`).
- **07:** Migrate `ColumnStoreSampleController` off legacy `StudyService`.
- **08a–08c:** Split `ColumnarStoreStudyViewController` into 3 separate PRs (`CustomDataService`, `ViolinPlotService`, `ClinicalDataDensityPlotService`).
- **Opportunistic:** Retire individual `org.cbioportal.legacy.web` controllers only when already changing them for a bug fix, security fix, or performance improvement.

---

## Adding a New Spec

Copy [`SPEC-TEMPLATE.md`](SPEC-TEMPLATE.md) into a new numbered file (`NN-short-kebab-title.md`), fill in every section using verified file paths from the repository, and add a row to the table above.
