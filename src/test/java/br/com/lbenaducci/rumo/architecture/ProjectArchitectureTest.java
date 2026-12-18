package br.com.lbenaducci.rumo.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
    packages = "br.com.lbenaducci.rumo",
    importOptions = ImportOption.DoNotIncludeTests.class)
class ProjectArchitectureTest {
  @ArchTest
  static final ArchRule PACKAGES_ALLOWLIST =
      classes()
          .should()
          .resideInAnyPackage(
              "br.com.lbenaducci.rumo.features.*.domain..",
              "br.com.lbenaducci.rumo.features.*.application..");
}
