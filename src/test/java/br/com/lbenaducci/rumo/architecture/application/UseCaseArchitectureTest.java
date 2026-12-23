package br.com.lbenaducci.rumo.architecture.application;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import br.com.lbenaducci.rumo.architecture.ArchitecturePackages;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

@AnalyzeClasses(
    packages = ArchitecturePackages.ROOT,
    importOptions = ImportOption.DoNotIncludeTests.class)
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

  private static ArchCondition<JavaClass> haveOnePublicMethod() {
    return new ArchCondition<>("have one public instance method and no static methods") {
      @Override
      public void check(JavaClass item, ConditionEvents events) {
        final long publicInstanceMethods =
            item.getMethods().stream()
                .filter(method -> method.getModifiers().contains(JavaModifier.PUBLIC))
                .filter(method -> !method.getModifiers().contains(JavaModifier.STATIC))
                .count();

        final long staticMethods =
            item.getMethods().stream()
                .filter(method -> method.getModifiers().contains(JavaModifier.STATIC))
                .count();

        events.add(
            new SimpleConditionEvent(
                item,
                publicInstanceMethods == 1,
                item.getName() + " has " + publicInstanceMethods + " public instance methods"));
        events.add(
            new SimpleConditionEvent(
                item,
                staticMethods == 0,
                item.getName() + " has " + staticMethods + " static methods"));
      }
    };
  }

  private static ArchCondition<JavaClass> haveFinalInstanceFields() {
    return new ArchCondition<>("have final instance fields") {
      @Override
      public void check(JavaClass item, ConditionEvents events) {
        item.getFields().stream()
            .filter(field -> !field.getModifiers().contains(JavaModifier.STATIC))
            .filter(field -> !field.getModifiers().contains(JavaModifier.FINAL))
            .forEach(field ->
                events.add(
                    SimpleConditionEvent.violated(field, field.getFullName() + " is not final")));
      }
    };
  }

  private static ArchCondition<JavaMethod> notReturnEntity() {
    return new ArchCondition<>("not return an entity") {
      @Override
      public void check(JavaMethod item, ConditionEvents events) {
        final boolean isAllowed =
            item.getReturnType().getAllInvolvedRawTypes().stream()
                .noneMatch(UseCaseArchitectureTest::isEntity);
        events.add(
            new SimpleConditionEvent(item, isAllowed, item.getFullName() + " returns an entity"));
      }
    };
  }

  private static boolean isEntity(JavaClass type) {
    return resideInAPackage(ArchitecturePackages.ENTITIES).test(type);
  }
}
