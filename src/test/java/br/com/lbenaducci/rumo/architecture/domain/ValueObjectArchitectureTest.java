package br.com.lbenaducci.rumo.architecture.domain;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import br.com.lbenaducci.rumo.architecture.ArchitecturePackages;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.List;

@AnalyzeClasses(
    packages = ArchitecturePackages.ROOT,
    importOptions = ImportOption.DoNotIncludeTests.class)
class ValueObjectArchitectureTest {
  private static final String VALUE_FIELD_NAME = "value";

  @ArchTest
  static final ArchRule VALUE_OBJECT_MUST_BE_RECORD_WITH_SINGLE_VALUE =
      classes()
          .that()
          .resideInAPackage(ArchitecturePackages.VALUE_OBJECTS)
          .should(beARecord())
          .andShould(haveOnlyValueInstanceField());

  private static ArchCondition<JavaClass> beARecord() {
    return new ArchCondition<>("be a record") {
      @Override
      public void check(JavaClass item, ConditionEvents events) {
        events.add(
            new SimpleConditionEvent(item, item.isRecord(), item.getName() + " is not a record"));
      }
    };
  }

  private static ArchCondition<JavaClass> haveOnlyValueInstanceField() {
    return new ArchCondition<>("have only one instance field named " + VALUE_FIELD_NAME) {
      @Override
      public void check(JavaClass item, ConditionEvents events) {
        final List<String> instanceFields =
            item.getFields().stream()
                .filter(field -> !field.getModifiers().contains(JavaModifier.STATIC))
                .map(JavaField::getName)
                .toList();

        events.add(
            new SimpleConditionEvent(
                item,
                instanceFields.equals(List.of(VALUE_FIELD_NAME)),
                item.getName()
                    + " should have only the instance field '"
                    + VALUE_FIELD_NAME
                    + "', but has "
                    + instanceFields));
      }
    };
  }
}
