package br.com.lbenaducci.rumo.architecture.domain;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
    packages = "br.com.lbenaducci.rumo",
    importOptions = ImportOption.DoNotIncludeTests.class)
class RepositoryArchitectureTest {
  private static final String REPOSITORY_PACKAGE =
      "br.com.lbenaducci.rumo.features.*.domain.repositories..";

  @ArchTest
  static final ArchRule REPOSITORY_RULE =
      classes()
          .that()
          .resideInAPackage(REPOSITORY_PACKAGE)
          .should()
          .beInterfaces()
          .andShould()
          .haveSimpleNameEndingWith("Repository");

  @ArchTest
  static final ArchRule MODELS_MUST_NOT_USE_REPOSITORY =
      noClasses()
          .that()
          .resideInAPackage("br.com.lbenaducci.rumo.features.*.domain.models..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage(REPOSITORY_PACKAGE);
}
