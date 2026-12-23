package br.com.lbenaducci.rumo.architecture.domain;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.properties.HasName.Predicates.name;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import br.com.lbenaducci.rumo.architecture.ArchitecturePackages;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
    packages = ArchitecturePackages.ROOT,
    importOptions = ImportOption.DoNotIncludeTests.class)
class DomainArchitectureTest {
  @ArchTest
  static final ArchRule DOMAIN_PACKAGES_ALLOWLIST =
      classes()
          .that()
          .resideInAPackage(ArchitecturePackages.DOMAIN)
          .should()
          .resideInAnyPackage(
              ArchitecturePackages.DATATYPES,
              ArchitecturePackages.ENTITIES,
              ArchitecturePackages.VALUE_OBJECTS,
              ArchitecturePackages.REPOSITORIES);

  @ArchTest
  static final ArchRule DOMAIN_IMPORTS_DENYLIST =
      noClasses()
          .that()
          .resideInAPackage(ArchitecturePackages.DOMAIN)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(ArchitecturePackages.APPLICATION);

  @ArchTest
  static final ArchRule DOMAIN_IMPORTS_ALLOWLIST =
      classes()
          .that()
          .resideInAPackage(ArchitecturePackages.DOMAIN)
          .should()
          .onlyDependOnClassesThat(
              resideInAnyPackage("java..", ArchitecturePackages.PROJECT)
                  .or(name("com.github.f4b6a3.uuid.UuidCreator")));
}
