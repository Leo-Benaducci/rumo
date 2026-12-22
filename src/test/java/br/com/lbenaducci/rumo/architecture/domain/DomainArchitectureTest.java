package br.com.lbenaducci.rumo.architecture.domain;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.properties.HasName.Predicates.name;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
    packages = "br.com.lbenaducci.rumo",
    importOptions = ImportOption.DoNotIncludeTests.class)
class DomainArchitectureTest {
  @ArchTest
  static final ArchRule DOMAIN_PACKAGES_ALLOWLIST =
      classes()
          .that()
          .resideInAPackage("br.com.lbenaducci.rumo.features.*.domain..")
          .should()
          .resideInAnyPackage(
              "br.com.lbenaducci.rumo.features.*.domain.models.datatypes..",
              "br.com.lbenaducci.rumo.features.*.domain.models.entities..",
              "br.com.lbenaducci.rumo.features.*.domain.models.valueobjects..",
              "br.com.lbenaducci.rumo.features.*.domain.repositories..");

  @ArchTest
  static final ArchRule DOMAIN_IMPORTS_DENYLIST =
      noClasses()
          .that()
          .resideInAPackage("..features..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..features..application..");

  @ArchTest
  static final ArchRule DOMAIN_IMPORTS_ALLOWLIST =
      classes()
          .that()
          .resideInAPackage("..features..domain..")
          .should()
          .onlyDependOnClassesThat(
              resideInAnyPackage("java..", "br.com.lbenaducci.rumo..")
                  .or(name("com.github.f4b6a3.uuid.UuidCreator")));
}
