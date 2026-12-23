package br.com.lbenaducci.rumo.architecture.domain;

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
class RepositoryArchitectureTest {

  @ArchTest
  static final ArchRule REPOSITORY_RULE =
      classes()
          .that()
          .resideInAPackage(ArchitecturePackages.REPOSITORIES)
          .should()
          .beInterfaces()
          .andShould()
          .haveSimpleNameEndingWith("Repository");

  @ArchTest
  static final ArchRule MODELS_MUST_NOT_USE_REPOSITORY =
      noClasses()
          .that()
          .resideInAPackage(ArchitecturePackages.MODELS)
          .should()
          .dependOnClassesThat()
          .resideInAPackage(ArchitecturePackages.REPOSITORIES);
}
