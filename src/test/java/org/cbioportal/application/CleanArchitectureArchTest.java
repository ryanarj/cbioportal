package org.cbioportal.application;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;

/**
 * Architecture test enforcing Clean Architecture layer boundaries and preventing legacy code
 * sprawl, in accordance with AGENTS.md ("New features should use the new persistence stack
 * (domain/infrastructure layers), not the legacy service layer").
 *
 * <p>Existing legacy coupling in {@code domain} and {@code application.rest} is explicitly
 * allowlisted as {@code TODO}s so it can be burned down incrementally without allowing new
 * regressions.
 */
@AnalyzeClasses(packages = "org.cbioportal", importOptions = ImportOption.DoNotIncludeTests.class)
public class CleanArchitectureArchTest {

  /**
   * Domain classes that currently reference {@code infrastructure} types and should be decoupled
   * into domain value objects.
   */
  private static final Set<String> DOMAIN_TO_INFRASTRUCTURE_ALLOWLIST =
      Set.of(
          "org.cbioportal.domain.coexpression.repository.CoExpressionRepository",
          "org.cbioportal.domain.coexpression.usecase.FetchCoExpressionsUseCase");

  /**
   * Domain classes that currently depend on legacy services or repositories and should be migrated
   * to domain repositories/use cases.
   */
  private static final Set<String> DOMAIN_TO_LEGACY_SERVICE_ALLOWLIST =
      Set.of(
          "org.cbioportal.domain.alteration.usecase.GetAlterationCountByGeneUseCase",
          "org.cbioportal.domain.alteration.usecase.GetCnaAlterationCountByGeneUseCase",
          "org.cbioportal.domain.coexpression.usecase.FetchCoExpressionsUseCase",
          "org.cbioportal.domain.sample.usecase.GetAllSamplesInStudyUseCase",
          "org.cbioportal.domain.sample.usecase.GetAllSamplesOfPatientInStudyUseCase",
          "org.cbioportal.domain.sample.usecase.GetMetaSamplesInStudyUseCase",
          "org.cbioportal.domain.sample.usecase.GetMetaSamplesOfPatientInStudyUseCase",
          "org.cbioportal.domain.sample.usecase.GetSampleInStudyUseCase");

  /**
   * Application REST classes that still reference legacy services or mappers during the transition.
   */
  private static final Set<String> APPLICATION_REST_TO_LEGACY_SERVICE_ALLOWLIST =
      Set.of(
          "org.cbioportal.application.rest.availability.UnavailableStudyIdentifiers",
          "org.cbioportal.application.rest.vcolumnstore.ColumnStoreSampleController",
          "org.cbioportal.application.rest.vcolumnstore.ColumnarStoreStudyViewController");

  /**
   * Existing controllers in {@code org.cbioportal.legacy.web}. No new controllers may be added
   * here; new endpoints belong in {@code org.cbioportal.application.rest}.
   */
  private static final Set<String> LEGACY_WEB_CONTROLLERS =
      Set.of(
          "org.cbioportal.legacy.web.AlterationDriverAnnotationController",
          "org.cbioportal.legacy.web.CacheController",
          "org.cbioportal.legacy.web.CacheStatsController",
          "org.cbioportal.legacy.web.CancerTypeController",
          "org.cbioportal.legacy.web.ClinicalAttributeController",
          "org.cbioportal.legacy.web.ClinicalAttributeCountController",
          "org.cbioportal.legacy.web.ClinicalDataController",
          "org.cbioportal.legacy.web.ClinicalDataEnrichmentController",
          "org.cbioportal.legacy.web.ClinicalEventController",
          "org.cbioportal.legacy.web.CopyNumberSegmentController",
          "org.cbioportal.legacy.web.DataAccessTokenController",
          "org.cbioportal.legacy.web.DiscreteCopyNumberController",
          "org.cbioportal.legacy.web.DiscreteCopyNumberCountController",
          "org.cbioportal.legacy.web.ExpressionEnrichmentController",
          "org.cbioportal.legacy.web.GeneController",
          "org.cbioportal.legacy.web.GenePanelController",
          "org.cbioportal.legacy.web.GenePanelDataController",
          "org.cbioportal.legacy.web.GenericAssayController",
          "org.cbioportal.legacy.web.GenericAssayDataController",
          "org.cbioportal.legacy.web.GenericAssayEnrichmentController",
          "org.cbioportal.legacy.web.GenesetController",
          "org.cbioportal.legacy.web.GenesetCorrelationController",
          "org.cbioportal.legacy.web.GenesetDataController",
          "org.cbioportal.legacy.web.GenesetHierarchyController",
          "org.cbioportal.legacy.web.IndexPageController",
          "org.cbioportal.legacy.web.InfoController",
          "org.cbioportal.legacy.web.LegacyApiController",
          "org.cbioportal.legacy.web.LoginPageController",
          "org.cbioportal.legacy.web.MatchMinerController",
          "org.cbioportal.legacy.web.MolecularDataController",
          "org.cbioportal.legacy.web.MolecularProfileController",
          "org.cbioportal.legacy.web.MrnaPercentileController",
          "org.cbioportal.legacy.web.MskEntityTranslationController",
          "org.cbioportal.legacy.web.MutationController",
          "org.cbioportal.legacy.web.MutationCountController",
          "org.cbioportal.legacy.web.MutationSpectrumController",
          "org.cbioportal.legacy.web.NamespaceAttributeController",
          "org.cbioportal.legacy.web.NamespaceAttributeCountController",
          "org.cbioportal.legacy.web.NamespaceDataController",
          "org.cbioportal.legacy.web.OAuth2DataAccessTokenController",
          "org.cbioportal.legacy.web.PatientController",
          "org.cbioportal.legacy.web.PublicVirtualStudiesController",
          "org.cbioportal.legacy.web.ReferenceGenomeGeneController",
          "org.cbioportal.legacy.web.ResourceDataController",
          "org.cbioportal.legacy.web.ResourceDefinitionController",
          "org.cbioportal.legacy.web.SamlAndBasicLoginController",
          "org.cbioportal.legacy.web.SampleController",
          "org.cbioportal.legacy.web.SampleListController",
          "org.cbioportal.legacy.web.ServerStatusController",
          "org.cbioportal.legacy.web.SessionServiceController",
          "org.cbioportal.legacy.web.SignificantCopyNumberRegionController",
          "org.cbioportal.legacy.web.SignificantlyMutatedGenesController",
          "org.cbioportal.legacy.web.StaticDataTimestampController",
          "org.cbioportal.legacy.web.StructuralVariantController",
          "org.cbioportal.legacy.web.StudyController",
          "org.cbioportal.legacy.web.StudyViewController",
          "org.cbioportal.legacy.web.SurvivalController",
          "org.cbioportal.legacy.web.TestController",
          "org.cbioportal.legacy.web.TreatmentController",
          "org.cbioportal.legacy.web.VariantCountController",
          "org.cbioportal.legacy.web.studyview.CustomDataController");

  private static boolean isInPackageOrSubpackage(JavaClass javaClass, String basePackage) {
    String pkg = javaClass.getPackageName();
    return pkg.equals(basePackage) || pkg.startsWith(basePackage + ".");
  }

  private static boolean isLegacyServiceOrPersistence(JavaClass targetClass) {
    boolean isLegacyService =
        isInPackageOrSubpackage(targetClass, "org.cbioportal.legacy.service")
            && !isInPackageOrSubpackage(targetClass, "org.cbioportal.legacy.service.exception")
            && !isInPackageOrSubpackage(targetClass, "org.cbioportal.legacy.service.util");
    boolean isLegacyPersistence =
        isInPackageOrSubpackage(targetClass, "org.cbioportal.legacy.persistence")
            && !isInPackageOrSubpackage(targetClass, "org.cbioportal.legacy.persistence.enums");
    return isLegacyService || isLegacyPersistence;
  }

  private static List<JavaClass> legacyDependencies(JavaClass javaClass) {
    return javaClass.getDirectDependenciesFromSelf().stream()
        .map(dep -> dep.getTargetClass())
        .filter(
            target ->
                isLegacyServiceOrPersistence(target)
                    && !target.getName().equals(javaClass.getName()))
        .toList();
  }

  private static boolean dependsOnInfrastructure(JavaClass javaClass) {
    return javaClass.getDirectDependenciesFromSelf().stream()
        .anyMatch(
            dep -> isInPackageOrSubpackage(dep.getTargetClass(), "org.cbioportal.infrastructure"));
  }

  private static boolean isLegacyWebController(JavaClass javaClass) {
    return isInPackageOrSubpackage(javaClass, "org.cbioportal.legacy.web")
        && (javaClass.isMetaAnnotatedWith(Controller.class)
            || javaClass.isMetaAnnotatedWith(RestController.class));
  }

  private static ArchCondition<JavaClass> notDependOnLegacy(Set<String> allowlist) {
    return new ArchCondition<>(
        "not depend on legacy services or persistence (unless allowlisted)") {
      @Override
      public void check(JavaClass javaClass, ConditionEvents events) {
        if (allowlist.contains(javaClass.getName())) {
          return;
        }
        legacyDependencies(javaClass)
            .forEach(
                target ->
                    events.add(
                        SimpleConditionEvent.violated(
                            javaClass,
                            javaClass.getName() + " depends on legacy class " + target.getName())));
      }
    };
  }

  @ArchTest
  static final ArchRule domain_must_not_depend_on_application =
      noClasses()
          .that()
          .resideInAPackage("org.cbioportal.domain..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("org.cbioportal.application..")
          .because("domain layer must remain independent of application/REST layer");

  @ArchTest
  static final ArchRule domain_must_not_depend_on_infrastructure =
      noClasses()
          .that()
          .resideInAPackage("org.cbioportal.domain..")
          .and(
              new DescribedPredicate<>("are not in DOMAIN_TO_INFRASTRUCTURE_ALLOWLIST") {
                @Override
                public boolean test(JavaClass javaClass) {
                  return !DOMAIN_TO_INFRASTRUCTURE_ALLOWLIST.contains(javaClass.getName());
                }
              })
          .should()
          .dependOnClassesThat()
          .resideInAPackage("org.cbioportal.infrastructure..")
          .because(
              "domain layer must depend on repository interfaces, not infrastructure adapters");

  @ArchTest
  static final ArchRule domain_must_not_depend_on_legacy_services_or_persistence =
      classes()
          .that()
          .resideInAPackage("org.cbioportal.domain..")
          .should(notDependOnLegacy(DOMAIN_TO_LEGACY_SERVICE_ALLOWLIST))
          .because("domain layer must not introduce new dependencies on legacy services or DAOs");

  @ArchTest
  static final ArchRule application_rest_must_not_depend_on_legacy_services_or_persistence =
      classes()
          .that()
          .resideInAPackage("org.cbioportal.application.rest..")
          .should(notDependOnLegacy(APPLICATION_REST_TO_LEGACY_SERVICE_ALLOWLIST))
          .because(
              "new application.rest endpoints should delegate to domain use cases, not legacy"
                  + " services (see AGENTS.md)");

  @ArchTest
  static final ArchRule no_new_legacy_web_controllers =
      classes()
          .that()
          .areMetaAnnotatedWith(Controller.class)
          .or()
          .areMetaAnnotatedWith(RestController.class)
          .and()
          .resideInAPackage("org.cbioportal.legacy.web..")
          .should(
              new ArchCondition<>("be in the existing LEGACY_WEB_CONTROLLERS allowlist") {
                @Override
                public void check(JavaClass javaClass, ConditionEvents events) {
                  if (!LEGACY_WEB_CONTROLLERS.contains(javaClass.getName())) {
                    events.add(
                        SimpleConditionEvent.violated(
                            javaClass,
                            javaClass.getName()
                                + " is a new controller in org.cbioportal.legacy.web. Add new"
                                + " controllers to org.cbioportal.application.rest instead."));
                  }
                }
              })
          .because(
              "new endpoints should be added to org.cbioportal.application.rest rather than"
                  + " org.cbioportal.legacy.web");

  @ArchTest
  static void allowlists_must_not_contain_stale_entries(JavaClasses classes) {
    List<String> staleEntries = new ArrayList<>();
    collectStaleEntries(
        classes,
        "DOMAIN_TO_INFRASTRUCTURE_ALLOWLIST",
        DOMAIN_TO_INFRASTRUCTURE_ALLOWLIST,
        CleanArchitectureArchTest::dependsOnInfrastructure,
        staleEntries);
    collectStaleEntries(
        classes,
        "DOMAIN_TO_LEGACY_SERVICE_ALLOWLIST",
        DOMAIN_TO_LEGACY_SERVICE_ALLOWLIST,
        javaClass -> !legacyDependencies(javaClass).isEmpty(),
        staleEntries);
    collectStaleEntries(
        classes,
        "APPLICATION_REST_TO_LEGACY_SERVICE_ALLOWLIST",
        APPLICATION_REST_TO_LEGACY_SERVICE_ALLOWLIST,
        javaClass -> !legacyDependencies(javaClass).isEmpty(),
        staleEntries);
    collectStaleEntries(
        classes,
        "LEGACY_WEB_CONTROLLERS",
        LEGACY_WEB_CONTROLLERS,
        CleanArchitectureArchTest::isLegacyWebController,
        staleEntries);
    if (!staleEntries.isEmpty()) {
      throw new AssertionError(
          "Stale allowlist entries found in CleanArchitectureArchTest (remove migrated or"
              + " deleted classes):\n  - "
              + String.join("\n  - ", staleEntries));
    }
  }

  private static void collectStaleEntries(
      JavaClasses classes,
      String allowlistName,
      Set<String> allowlist,
      Predicate<JavaClass> stillNeedsException,
      List<String> staleEntries) {
    for (String className : allowlist) {
      if (!classes.contain(className)) {
        staleEntries.add(allowlistName + ": " + className + " (class does not exist)");
      } else if (!stillNeedsException.test(classes.get(className))) {
        staleEntries.add(allowlistName + ": " + className + " (no longer needs exception)");
      }
    }
  }
}
