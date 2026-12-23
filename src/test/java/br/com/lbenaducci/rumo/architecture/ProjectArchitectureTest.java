package br.com.lbenaducci.rumo.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeProject
class ProjectArchitectureTest {
  @ArchTest
  static final ArchRule PACKAGES_ALLOWLIST =
      classes()
          .should()
          .resideInAnyPackage(ArchitecturePackages.DOMAIN, ArchitecturePackages.APPLICATION);
}
