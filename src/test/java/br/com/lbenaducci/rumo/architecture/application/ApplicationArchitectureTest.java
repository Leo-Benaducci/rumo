package br.com.lbenaducci.rumo.architecture.application;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import br.com.lbenaducci.rumo.architecture.ArchitecturePackages;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
    packages = ArchitecturePackages.ROOT,
    importOptions = ImportOption.DoNotIncludeTests.class)
class ApplicationArchitectureTest {
  @ArchTest
  static final ArchRule APPLICATION_PACKAGES_ALLOWLIST =
      classes()
          .that()
          .resideInAPackage(ArchitecturePackages.APPLICATION)
          .should()
          .resideInAnyPackage(ArchitecturePackages.QUERIES, ArchitecturePackages.USE_CASES);

  @ArchTest
  static final ArchRule APPLICATION_IMPORTS_ALLOWLIST =
      classes()
          .that()
          .resideInAPackage(ArchitecturePackages.APPLICATION)
          .should()
          .onlyDependOnClassesThat()
          .resideInAnyPackage("java..", ArchitecturePackages.PROJECT);
}
