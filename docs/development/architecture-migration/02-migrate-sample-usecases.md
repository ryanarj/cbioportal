# Spec 02: Migrate 5 Sample Use Cases off Legacy Services

- **Status:** Ready
- **Prerequisites:** None (allowlist edit requires PR #12547 to be merged first)
- **Allowlist Delta:** `DOMAIN_TO_LEGACY_SERVICE_ALLOWLIST` — remove 5 entries:
  - `org.cbioportal.domain.sample.usecase.GetAllSamplesInStudyUseCase`
  - `org.cbioportal.domain.sample.usecase.GetAllSamplesOfPatientInStudyUseCase`
  - `org.cbioportal.domain.sample.usecase.GetMetaSamplesInStudyUseCase`
  - `org.cbioportal.domain.sample.usecase.GetMetaSamplesOfPatientInStudyUseCase`
  - `org.cbioportal.domain.sample.usecase.GetSampleInStudyUseCase`
- **Estimated Size:** Small (~150 lines across 5 tiny use cases + repository/test updates)
- **Risk:** Low

## Goal
Replace legacy `StudyService` and `PatientService` existence checks inside the 5 `org.cbioportal.domain.sample.usecase.*` classes with domain repository interfaces (`CancerStudyRepository` / `PatientRepository`).

## Non-Goals
- Do **not** migrate `StudyService` or `PatientService` themselves.
- Do **not** change REST controller endpoints or HTTP status mapping for `StudyNotFoundException`, `PatientNotFoundException`, or `SampleNotFoundException`.
- Do **not** remove `org.cbioportal.legacy.service.exception.*` imports (those exception classes are explicitly excluded from the legacy-dependency rule in `CleanArchitectureArchTest`).

## Scope (Read Before Editing)
- `src/main/java/org/cbioportal/domain/sample/usecase/GetAllSamplesInStudyUseCase.java`
- `src/main/java/org/cbioportal/domain/sample/usecase/GetAllSamplesOfPatientInStudyUseCase.java`
- `src/main/java/org/cbioportal/domain/sample/usecase/GetMetaSamplesInStudyUseCase.java`
- `src/main/java/org/cbioportal/domain/sample/usecase/GetMetaSamplesOfPatientInStudyUseCase.java`
- `src/main/java/org/cbioportal/domain/sample/usecase/GetSampleInStudyUseCase.java`
- Corresponding domain repository interfaces & ClickHouse implementations (verify existing methods in `org.cbioportal.domain.cancerstudy.repository` and `org.cbioportal.domain.patient.repository`)
- Add/update unit tests under `src/test/java/org/cbioportal/domain/sample/usecase/` *(directory does not exist yet; create unit tests mocking the domain repository interfaces)*

## Current Violation
- `GetAllSamplesInStudyUseCase` imports `org.cbioportal.legacy.service.StudyService`
- `GetMetaSamplesInStudyUseCase` imports `org.cbioportal.legacy.service.StudyService`
- `GetSampleInStudyUseCase` imports `org.cbioportal.legacy.service.StudyService`
- `GetAllSamplesOfPatientInStudyUseCase` imports `org.cbioportal.legacy.service.PatientService`
- `GetMetaSamplesOfPatientInStudyUseCase` imports `org.cbioportal.legacy.service.PatientService`

## Target Layer Contract
- Each use case validates study (and patient, where applicable) existence via domain repository methods instead of legacy `StudyService` / `PatientService`.
- If an existence check method is missing from the domain repository interface, add the minimal method and implement it in the corresponding ClickHouse adapter.
- Continue throwing the exact same `StudyNotFoundException`, `PatientNotFoundException`, and `SampleNotFoundException` types.

## Security & Compatibility Invariants
- [ ] All 5 use cases preserve identical `execute(...)` method signatures and exception behavior.
- [ ] Any new ClickHouse SQL query includes a study-filter predicate (`AllClickhouseMappersStudyFilterArchTest`).
- [ ] Existing callers (e.g., `ColumnStoreSampleController`) require zero behavioral changes.

## Agent Checklist
- Read `AGENTS.md` and every file in `Scope` before editing.
- Check existing callers of the 5 use cases' constructors in both `src/main` and `src/test`.
- Update unit tests to mock the domain repository interfaces instead of `StudyService` / `PatientService`.
- Keep formatting compliant with Spotless.

## Verification Gate
```bash
mvn spotless:check
mvn test -Dtest="*Sample*UseCaseTest",AllClickhouseMappersStudyFilterArchTest
```
*(Include `CleanArchitectureArchTest` if PR #12547 is merged on the base branch.)*
