package br.com.lbenaducci.rumo.architecture.domain;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import br.com.lbenaducci.rumo.architecture.ArchitecturePackages;
import com.tngtech.archunit.core.domain.JavaClass;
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
class DataTypeArchitectureTest {
  @ArchTest
  static final ArchRule DATA_TYPE_RULE =
      classes()
          .that()
          .resideInAPackage(ArchitecturePackages.DATATYPES)
          .should(isEnumOrRecordOrSealedInterface());

  private static ArchCondition<JavaClass> isEnumOrRecordOrSealedInterface() {
    return new ArchCondition<>("be an enum, record or sealed interface") {
      @Override
      public void check(JavaClass item, ConditionEvents events) {
        final boolean isAllowed =
            item.isEnum() || item.isRecord() || (item.isInterface() && item.isSealed());
        events.add(
            new SimpleConditionEvent(
                item, isAllowed, item.getName() + " is not an enum, record or sealed interface"));
      }
    };
  }
}
