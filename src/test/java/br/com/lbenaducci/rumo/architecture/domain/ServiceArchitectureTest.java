package br.com.lbenaducci.rumo.architecture.domain;

import static br.com.lbenaducci.rumo.architecture.domain.FeatureConditions.useOnlyEntitiesOfTheirOwnFeature;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
    packages = "br.com.lbenaducci.rumo",
    importOptions = ImportOption.DoNotIncludeTests.class)
class ServiceArchitectureTest {
  private static final String SERVICE_PACKAGE = "..domain.services..";
  private static final String SERVICE_SUFFIX = "Service";

  @ArchTest
  static final ArchRule SERVICES_SHOULD_RESIDE_IN_SERVICES_PACKAGE =
      classes()
          .that()
          .haveSimpleNameEndingWith(SERVICE_SUFFIX)
          .should()
          .resideInAPackage(SERVICE_PACKAGE);

  @ArchTest
  static final ArchRule SERVICES_SHOULD_ONLY_USE_ENTITIES_OF_THEIR_OWN_FEATURE =
      classes().that().resideInAPackage(SERVICE_PACKAGE).should(useOnlyEntitiesOfTheirOwnFeature());
}
