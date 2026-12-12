package br.com.lbenaducci.rumo.architecture.domain;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class FeatureConditions {
  private static final String ENTITY_PACKAGE = "..domain.models.entities..";
  private static final Pattern FEATURE = Pattern.compile("\\.features\\.([^.]+)\\.");

  private FeatureConditions() {}

  static ArchCondition<JavaClass> useOnlyEntitiesOfTheirOwnFeature() {
    return new ArchCondition<>("use only entities of their own feature") {
      @Override
      public void check(JavaClass item, ConditionEvents events) {
        final String feature = featureOf(item.getName());
        item.getDirectDependenciesFromSelf().stream()
            .map(dependency -> dependency.getTargetClass().getBaseComponentType())
            .filter(resideInAPackage(ENTITY_PACKAGE))
            .map(JavaClass::getName)
            .filter(target -> !featureOf(target).equals(feature))
            .distinct()
            .forEach(target ->
                events.add(
                    SimpleConditionEvent.violated(
                        item,
                        "%s (feature '%s') uses entity %s from feature '%s'"
                            .formatted(item.getName(), feature, target, featureOf(target)))));
      }
    };
  }

  private static String featureOf(final String className) {
    final Matcher matcher = FEATURE.matcher(className);
    return matcher.find() ? matcher.group(1) : "";
  }
}
