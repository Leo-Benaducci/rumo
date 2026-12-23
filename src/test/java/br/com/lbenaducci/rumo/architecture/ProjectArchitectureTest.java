package br.com.lbenaducci.rumo.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
    packages = ArchitecturePackages.ROOT,
    importOptions = ImportOption.DoNotIncludeTests.class)
class ProjectArchitectureTest {
  @ArchTest
  static final ArchRule PACKAGES_ALLOWLIST =
      classes()
          .should()
          .resideInAnyPackage(ArchitecturePackages.DOMAIN, ArchitecturePackages.APPLICATION);
}
