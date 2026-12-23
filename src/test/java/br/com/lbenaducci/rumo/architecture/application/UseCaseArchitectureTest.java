package br.com.lbenaducci.rumo.architecture.application;

import static br.com.lbenaducci.rumo.architecture.application.ApplicationConditions.haveFinalInstanceFields;
import static br.com.lbenaducci.rumo.architecture.application.ApplicationConditions.haveOnePublicMethod;
import static br.com.lbenaducci.rumo.architecture.application.ApplicationConditions.notReturnEntity;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import br.com.lbenaducci.rumo.architecture.AnalyzeProject;
import br.com.lbenaducci.rumo.architecture.ArchitecturePackages;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeProject
class UseCaseArchitectureTest {
  private static final String SUFFIX = "UseCase";

  @ArchTest
  static final ArchRule USE_CASE_TYPES_MUST_HAVE_VALID_SUFFIX =
      classes()
          .that()
          .resideInAPackage(ArchitecturePackages.USE_CASES)
          .should()
          .haveSimpleNameEndingWith(SUFFIX)
          .orShould()
          .haveSimpleNameEndingWith("Command")
          .orShould()
          .haveSimpleNameEndingWith("Outcome");

  @ArchTest
  static final ArchRule USE_CASE_MUST_HAVE_ONE_PUBLIC_METHOD =
      classes()
          .that()
          .resideInAPackage(ArchitecturePackages.USE_CASES)
          .and()
          .haveSimpleNameEndingWith(SUFFIX)
          .should(haveOnePublicMethod());

  @ArchTest
  static final ArchRule COMMAND_AND_OUTCOME_FIELDS_MUST_BE_FINAL =
      classes()
          .that()
          .resideInAPackage(ArchitecturePackages.USE_CASES)
          .and()
          .haveNameMatching(".*(Command|Outcome)")
          .should(haveFinalInstanceFields());

  @ArchTest
  static final ArchRule USE_CASE_MUST_NOT_DEPEND_ON_QUERY_OR_USE_CASE =
      noClasses()
          .that()
          .resideInAPackage(ArchitecturePackages.USE_CASES)
          .should()
          .dependOnClassesThat(
              resideInAPackage(ArchitecturePackages.PROJECT)
                  .and(simpleNameEndingWith("Query").or(simpleNameEndingWith("UseCase"))));

  @ArchTest
  static final ArchRule USE_CASE_TYPES_MUST_NOT_RETURN_ENTITY =
      methods()
          .that()
          .areDeclaredInClassesThat()
          .resideInAPackage(ArchitecturePackages.USE_CASES)
          .and()
          .arePublic()
          .should(notReturnEntity());
}
