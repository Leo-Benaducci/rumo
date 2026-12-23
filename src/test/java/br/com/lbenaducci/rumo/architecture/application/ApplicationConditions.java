package br.com.lbenaducci.rumo.architecture.application;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;

import br.com.lbenaducci.rumo.architecture.ArchitecturePackages;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

final class ApplicationConditions {
  private ApplicationConditions() {}

  static ArchCondition<JavaClass> haveOnePublicMethod() {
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

  static ArchCondition<JavaClass> haveFinalInstanceFields() {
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

  static ArchCondition<JavaMethod> notReturnEntity() {
    return new ArchCondition<>("not return an entity") {
      @Override
      public void check(JavaMethod item, ConditionEvents events) {
        final boolean isAllowed =
            item.getReturnType().getAllInvolvedRawTypes().stream()
                .noneMatch(ApplicationConditions::isEntity);
        events.add(
            new SimpleConditionEvent(item, isAllowed, item.getFullName() + " returns an entity"));
      }
    };
  }

  private static boolean isEntity(JavaClass type) {
    return resideInAPackage(ArchitecturePackages.ENTITIES).test(type);
  }
}
