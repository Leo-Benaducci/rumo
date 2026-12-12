package br.com.lbenaducci.rumo.architecture.domain;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@AnalyzeClasses(
    packages = "br.com.lbenaducci.rumo",
    importOptions = ImportOption.DoNotIncludeTests.class)
class RepositoryArchitectureTest {
  private static final String REPOSITORY_PACKAGE = "..domain.repositories..";
  private static final String ENTITY_PACKAGE = "..domain.models.entities..";
  private static final String REPOSITORY_SUFFIX = "Repository";
  private static final Pattern FEATURE = Pattern.compile("\\.features\\.([^.]+)\\.");

  @ArchTest
  static final ArchRule REPOSITORIES_SHOULD_BE_INTERFACES =
      classes().that().resideInAPackage(REPOSITORY_PACKAGE).should().beInterfaces();

  @ArchTest
  static final ArchRule REPOSITORIES_SHOULD_HAVE_REPOSITORY_SUFFIX =
      classes()
          .that()
          .resideInAPackage(REPOSITORY_PACKAGE)
          .should()
          .haveSimpleNameEndingWith(REPOSITORY_SUFFIX);

  @ArchTest
  static final ArchRule REPOSITORIES_SHOULD_ONLY_USE_ENTITIES_OF_THEIR_OWN_FEATURE =
      classes()
          .that()
          .resideInAPackage(REPOSITORY_PACKAGE)
          .should(useOnlyEntitiesOfTheirOwnFeature());

  private static ArchCondition<JavaClass> useOnlyEntitiesOfTheirOwnFeature() {
    return new ArchCondition<>("use only entities of their own feature") {
      @Override
      public void check(JavaClass item, ConditionEvents events) {
        final String feature = featureOf(item);
        item.getDirectDependenciesFromSelf().stream()
            .map(dependency -> dependency.getTargetClass().getBaseComponentType())
            .filter(resideInAPackage(ENTITY_PACKAGE))
            .filter(target -> !featureOf(target).equals(feature))
            .map(JavaClass::getName)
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

  private static String featureOf(final JavaClass javaClass) {
    return featureOf(javaClass.getName());
  }

  private static String featureOf(final String className) {
    final Matcher matcher = FEATURE.matcher(className);
    return matcher.find() ? matcher.group(1) : "";
  }
}
