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
class QueryArchitectureTest {
  private static final String QUERY_SUFFIX = "Query";

  @ArchTest
  static final ArchRule QUERY_TYPES_MUST_HAVE_VALID_SUFFIX =
      classes()
          .that()
          .resideInAPackage(ArchitecturePackages.QUERIES)
          .should()
          .haveSimpleNameEndingWith(QUERY_SUFFIX)
          .orShould()
          .haveSimpleNameEndingWith("Criteria")
          .orShould()
          .haveSimpleNameEndingWith("Result");

  @ArchTest
  static final ArchRule QUERY_MUST_HAVE_ONE_PUBLIC_METHOD =
      classes()
          .that()
          .resideInAPackage(ArchitecturePackages.QUERIES)
          .and()
          .haveSimpleNameEndingWith(QUERY_SUFFIX)
          .should(haveOnePublicMethod());

  @ArchTest
  static final ArchRule CRITERIA_AND_RESULT_FIELDS_MUST_BE_FINAL =
      classes()
          .that()
          .resideInAPackage(ArchitecturePackages.QUERIES)
          .and()
          .haveNameMatching(".*(Criteria|Result)")
          .should(haveFinalInstanceFields());

  @ArchTest
  static final ArchRule QUERY_MUST_NOT_DEPEND_ON_QUERY_OR_USE_CASE =
      noClasses()
          .that()
          .resideInAPackage(ArchitecturePackages.QUERIES)
          .should()
          .dependOnClassesThat(
              resideInAPackage(ArchitecturePackages.PROJECT)
                  .and(simpleNameEndingWith("Query").or(simpleNameEndingWith("UseCase"))));

  @ArchTest
  static final ArchRule QUERY_TYPES_MUST_NOT_RETURN_ENTITY =
      methods()
          .that()
          .areDeclaredInClassesThat()
          .resideInAPackage(ArchitecturePackages.QUERIES)
          .and()
          .arePublic()
          .should(notReturnEntity());
}
