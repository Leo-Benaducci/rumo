package br.com.lbenaducci.rumo.architecture.application;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
    packages = "br.com.lbenaducci.rumo",
    importOptions = ImportOption.DoNotIncludeTests.class)
class ApplicationArchitectureTest {
  @ArchTest
  static final ArchRule APPLICATION_PACKAGES_ALLOWLIST =
      classes()
          .that()
          .resideInAPackage("br.com.lbenaducci.rumo.features.*.application..")
          .should()
          .resideInAnyPackage(
              "br.com.lbenaducci.rumo.features.*.application.queries.*..",
              "br.com.lbenaducci.rumo.features.*.application.usecases.*..");

  @ArchTest
  static final ArchRule APPLICATION_IMPORTS_ALLOWLIST =
      classes()
          .that()
          .resideInAPackage("..features..application..")
          .should()
          .onlyDependOnClassesThat()
          .resideInAnyPackage("java..", "br.com.lbenaducci.rumo..");
}
