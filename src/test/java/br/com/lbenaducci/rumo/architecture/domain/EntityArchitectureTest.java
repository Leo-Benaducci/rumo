package br.com.lbenaducci.rumo.architecture.domain;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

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
class EntityArchitectureTest {
  private static final String ENTITY_PACKAGE = "..domain.models.entities..";
  private static final String VO_PACKAGE = "..domain.models.valueobjects..";
  private static final String ID_ATTRIBUTE = "id";
  private static final String ID_SUFFIX = "Id";

  @ArchTest
  static final ArchRule ENTITIES_SHOULD_HAVE_A_FINAL_ID_OF_ITS_OWN_ID_TYPE =
      classes()
          .that()
          .resideInAPackage(ENTITY_PACKAGE)
          .and()
          .areNotInterfaces()
          .should(haveAFinalIdOfItsOwnIdType());

  @ArchTest
  static final ArchRule ENTITIES_SHOULD_IMPLEMENT_EQUALS_AND_HASHCODE_USING_ONLY_ID =
      classes()
          .that()
          .resideInAPackage(ENTITY_PACKAGE)
          .and()
          .areNotInterfaces()
          .should(implementEqualsAndHashcodeUsingOnlyId());

  private static ArchCondition<JavaClass> haveAFinalIdOfItsOwnIdType() {
    return new ArchCondition<>(
        "have a final attribute '%s' typed as <EntityName>%s from the value objects package"
            .formatted(ID_ATTRIBUTE, ID_SUFFIX)) {
      @Override
      public void check(JavaClass item, ConditionEvents events) {
        final String expectedType = item.getSimpleName() + ID_SUFFIX;
        final Optional<JavaField> id =
            item.getFields().stream()
                .filter(f -> f.getName().equals(ID_ATTRIBUTE))
                .filter(f -> !f.getModifiers().contains(JavaModifier.STATIC))
                .findFirst();
        final boolean ok =
            id.map(f ->
                    f.getModifiers().contains(JavaModifier.FINAL)
                        && f.getRawType().getSimpleName().equals(expectedType)
                        && resideInAPackage(VO_PACKAGE).test(f.getRawType()))
                .orElse(false);
        final String found =
            id.map(f ->
                    (f.getModifiers().contains(JavaModifier.FINAL) ? "final " : "non-final ")
                        + f.getRawType().getName())
                .orElse("no attribute '" + ID_ATTRIBUTE + "'");
        final String errorMessage =
            "%s should have a final attribute '%s' of type %s in %s, but has %s"
                .formatted(item.getName(), ID_ATTRIBUTE, expectedType, VO_PACKAGE, found);
        events.add(new SimpleConditionEvent(item, ok, errorMessage));
      }
    };
  }

  private static ArchCondition<JavaClass> implementEqualsAndHashcodeUsingOnlyId() {
    return new ArchCondition<>("implement equals and hashCode using only '" + ID_ATTRIBUTE + "'") {
      @Override
      public void check(JavaClass item, ConditionEvents events) {
        final boolean hasValidEquals =
            item.tryGetMethod("equals", Object.class).map(m -> usesOnlyId(item, m)).orElse(false);
        final boolean hasValidHashCode =
            item.tryGetMethod("hashCode").map(m -> usesOnlyId(item, m)).orElse(false);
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
            "%s should implement %s using only '%s' attribute"
                .formatted(item.getName(), invalidMethods, ID_ATTRIBUTE);
        events.add(new SimpleConditionEvent(item, false, errorMessage));
      }
    };
  }

  private static boolean usesOnlyId(final JavaClass item, final JavaMethod method) {
    final List<String> accessedFields =
        method.getFieldAccesses().stream()
            .filter(a -> a.getTargetOwner().equals(item))
            .map(a -> a.getTarget().getName())
            .toList();
    final boolean callsOtherOwnMethods =
        method.getMethodCallsFromSelf().stream()
            .anyMatch(c ->
                c.getTargetOwner().equals(item) && !c.getTarget().getName().equals(ID_ATTRIBUTE));
    return accessedFields.contains(ID_ATTRIBUTE)
        && accessedFields.stream().allMatch(ID_ATTRIBUTE::equals)
        && !callsOtherOwnMethods;
  }
}
