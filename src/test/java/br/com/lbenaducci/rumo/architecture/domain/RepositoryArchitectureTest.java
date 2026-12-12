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
class RepositoryArchitectureTest {
  private static final String REPOSITORY_PACKAGE = "..domain.repositories..";
  private static final String REPOSITORY_SUFFIX = "Repository";

  @ArchTest
  static final ArchRule REPOSITORIES_SHOULD_BE_INTERFACES =
      classes().that().resideInAPackage(REPOSITORY_PACKAGE).should().beInterfaces();

  @ArchTest
  static final ArchRule REPOSITORIES_SHOULD_HAVE_REPOSITORY_SUFFIX =
      classes()
          .that()
          .resideInAPackage(REPOSITORY_PACKAGE)
          .should()
          .haveSimpleNameEndingWith(REPOSITORY_SUFFIX);

  @ArchTest
  static final ArchRule REPOSITORIES_SHOULD_ONLY_USE_ENTITIES_OF_THEIR_OWN_FEATURE =
      classes()
          .that()
          .resideInAPackage(REPOSITORY_PACKAGE)
          .should(useOnlyEntitiesOfTheirOwnFeature());
}
