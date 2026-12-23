package br.com.lbenaducci.rumo.architecture.domain;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.constructors;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;

import br.com.lbenaducci.rumo.architecture.ArchitecturePackages;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaFieldAccess;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.Set;

@AnalyzeClasses(
    packages = ArchitecturePackages.ROOT,
    importOptions = ImportOption.DoNotIncludeTests.class)
class EntityArchitectureTest {
  @ArchTest
  static final ArchRule ENTITY_RULE =
      classes()
          .that()
          .resideInAPackage(ArchitecturePackages.ENTITIES)
          .should()
          .notBeRecords()
          .andShould(hasIdField())
          .andShould(hasEqualsAndHashCodeForId());

  @ArchTest
  static final ArchRule ENTITY_NO_SETTER_METHODS_RULE =
      methods()
          .that()
          .areDeclaredInClassesThat()
          .resideInAPackage(ArchitecturePackages.ENTITIES)
          .and()
          .arePublic()
          .should()
          .haveNameNotMatching("set[A-Z].*");

  @ArchTest
  static final ArchRule ENTITY_HAS_PRIVATE_CONSTRUCTOR =
      constructors()
          .that()
          .areDeclaredInClassesThat()
          .resideInAPackage(ArchitecturePackages.ENTITIES)
          .should()
          .bePrivate();

  private static ArchCondition<JavaClass> hasIdField() {
    return new ArchCondition<>("have final value object id field following pattern [className]Id") {
      @Override
      public void check(JavaClass item, ConditionEvents events) {
        final boolean isAllowed =
            item.tryGetField("id")
                .map(f ->
                    f.getRawType().getSimpleName().equals(item.getSimpleName() + "Id")
                        && f.getModifiers().contains(JavaModifier.FINAL))
                .orElse(false);
        events.add(
            new SimpleConditionEvent(
                item,
                isAllowed,
                "%s doesn't have final id field '%s'"
                    .formatted(item.getName(), item.getSimpleName() + "Id")));
      }
    };
  }

  private static ArchCondition<JavaClass> hasEqualsAndHashCodeForId() {
    return new ArchCondition<>("have equals and hashcode for id") {
      @Override
      public void check(JavaClass item, ConditionEvents events) {
        final boolean hasEquals =
            item.tryGetMethod("equals", Object.class)
                .map(EntityArchitectureTest::usesOnlyId)
                .orElse(false);
        final boolean hasHashCode =
            item.tryGetMethod("hashCode").map(EntityArchitectureTest::usesOnlyId).orElse(false);

        events.add(
            new SimpleConditionEvent(
                item,
                hasEquals && hasHashCode,
                "%s doesn't have equals and hashcode using only id".formatted(item.getName())));
      }
    };
  }

  private static boolean usesOnlyId(JavaMethod method) {
    final Set<JavaFieldAccess> accesses = method.getFieldAccesses();
    return !accesses.isEmpty()
        && accesses.stream().allMatch(access -> "id".equals(access.getName()));
  }
}
