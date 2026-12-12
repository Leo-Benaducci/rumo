package br.com.lbenaducci.rumo.architecture.domain;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.List;
import java.util.Optional;

@AnalyzeClasses(
    packages = "br.com.lbenaducci.rumo",
    importOptions = ImportOption.DoNotIncludeTests.class)
class ValueObjectArchitectureTest {
  private static final String VO_PACKAGE = "..domain.models.valueobjects..";
  private static final String ATTRIBUTE_NAME = "value";

  @ArchTest
  static final ArchRule VALUE_OBJECTS_HAS_SINGLE_VALUE =
      classes()
          .that()
          .resideInAPackage(VO_PACKAGE)
          .and()
          .areNotInterfaces()
          .should(haveASingleAttribute());

  @ArchTest
  static final ArchRule VALUE_OBJECTS_SHOULD_IMPLEMENT_EQUALS_AND_HASHCODE =
      classes()
          .that()
          .resideInAPackage(VO_PACKAGE)
          .and()
          .areNotInterfaces()
          .should(implementEqualsAndHashcode());

  @ArchTest
  static final ArchRule VALUE_OBJECTS_SHOULD_NOT_BE_ENUMS =
      noClasses().that().resideInAPackage(VO_PACKAGE).should().beEnums();

  @ArchTest
  static final ArchRule VALUE_OBJECTS_SHOULD_BE_FINAL =
      classes()
          .that()
          .resideInAPackage(VO_PACKAGE)
          .and()
          .areNotInterfaces()
          .and()
          .doNotHaveModifier(JavaModifier.ABSTRACT)
          .should()
          .haveModifier(JavaModifier.FINAL);

  private static ArchCondition<JavaClass> haveASingleAttribute() {
    return new ArchCondition<>("have a single final attribute named 'value'") {
      @Override
      public void check(JavaClass item, ConditionEvents events) {
        final List<JavaField> fields =
            item.getAllFields().stream()
                .filter(f -> !f.getModifiers().contains(JavaModifier.STATIC))
                .filter(f -> !f.getModifiers().contains(JavaModifier.SYNTHETIC))
                .toList();
        final boolean ok =
            fields.size() == 1
                && fields.getFirst().getName().equals(ATTRIBUTE_NAME)
                && fields.getFirst().getModifiers().contains(JavaModifier.FINAL);
        final List<String> description =
            fields.stream()
                .map(f ->
                    f.getModifiers().contains(JavaModifier.FINAL)
                        ? f.getName()
                        : f.getName() + " (non-final)")
                .toList();
        final String errorMessage =
            "%s should have a single final attribute '%s', but has %s"
                .formatted(item.getName(), ATTRIBUTE_NAME, description);
        events.add(new SimpleConditionEvent(item, ok, errorMessage));
      }
    };
  }

  private static ArchCondition<JavaClass> implementEqualsAndHashcode() {
    return new ArchCondition<>("implement equals and hashcode") {
      @Override
      public void check(JavaClass item, ConditionEvents events) {
        if (item.isAssignableTo(Record.class)) {
          return;
        }
        final boolean hasValidEquals =
            findInHierarchy(item, "equals", Object.class)
                .map(m -> usesAttribute(item, m))
                .orElse(false);
        final boolean hasValidHashCode =
            findInHierarchy(item, "hashCode").map(m -> usesAttribute(item, m)).orElse(false);
        if (hasValidEquals && hasValidHashCode) {
          return;
        }
        final String invalidMethods;
        if (hasValidHashCode) {
          invalidMethods = "equals";
        } else if (hasValidEquals) {
          invalidMethods = "hashCode";
        } else {
          invalidMethods = "equals and hashCode";
        }
        final String errorMessage =
            "%s should implement %s using '%s' attribute"
                .formatted(item.getName(), invalidMethods, ATTRIBUTE_NAME);
        events.add(new SimpleConditionEvent(item, false, errorMessage));
      }
    };
  }

  /** The implementation that applies to the class: its own, or the closest inherited one. */
  private static Optional<JavaMethod> findInHierarchy(
      final JavaClass item, final String name, final Class<?>... parameterTypes) {
    return item.getClassHierarchy().stream()
        .map(c -> c.tryGetMethod(name, parameterTypes))
        .flatMap(Optional::stream)
        .findFirst();
  }

  private static boolean usesAttribute(final JavaClass item, final JavaMethod method) {
    return method.getFieldAccesses().stream()
        .anyMatch(f ->
            f.getTarget().getName().equals(ATTRIBUTE_NAME)
                && item.getClassHierarchy().contains(f.getTargetOwner()));
  }
}
