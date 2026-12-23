package br.com.lbenaducci.rumo.features.category.application.usecases.edit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Appearance;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Brightness;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Color;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Icon;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Saturation;
import br.com.lbenaducci.rumo.features.category.domain.models.entities.Category;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryDescription;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryId;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryName;
import br.com.lbenaducci.rumo.features.category.domain.repositories.CategoryRepository;
import br.com.lbenaducci.rumo.features.category.infrastructure.persistence.repositories.InMemoryCategoryRepository;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

class EditCategoryUseCaseTest {
  private static final CategoryId ID = CategoryId.generate();
  private static final String NEW_NAME = "Mercado";
  private static final String NEW_DESCRIPTION = "Compras do mercado";
  private static final Appearance NEW_APPEARANCE =
      new Appearance(Icon.ELLIPSIS, Color.GRAY, Saturation.VIVID, Brightness.DARK);

  @Test
  void givenValidCommandShouldSaveOnlyTheEditedCategory() {
    final Category other = category(CategoryId.generate());
    final CategoryRepository repository = new InMemoryCategoryRepository(category(ID), other);
    new EditCategoryUseCase(repository).execute(command(ID, NEW_NAME, NEW_DESCRIPTION));
    final Category expected =
        Category.restore(
            ID,
            new CategoryName(NEW_NAME),
            new CategoryDescription(NEW_DESCRIPTION),
            NEW_APPEARANCE);
    assertThat(repository.findAll())
        .usingRecursiveFieldByFieldElementComparator()
        .containsExactlyInAnyOrder(expected, other);
  }

  @Test
  void givenCommandWithoutDescriptionShouldRemoveDescription() {
    final CategoryRepository repository = new InMemoryCategoryRepository(category(ID));
    new EditCategoryUseCase(repository).execute(command(ID, NEW_NAME, null));
    assertThat(repository.findAll()).singleElement().extracting(Category::description).isNull();
  }

  @Test
  void givenUnknownIdShouldThrowExceptionAndSaveNothing() {
    final CategoryRepository repository = new InMemoryCategoryRepository();
    final EditCategoryUseCase useCase = new EditCategoryUseCase(repository);
    final EditCategoryCommand command = command(ID, NEW_NAME, NEW_DESCRIPTION);
    assertThatExceptionOfType(NoSuchElementException.class)
        .isThrownBy(() -> useCase.execute(command))
        .withMessage("Category not found");
    assertThat(repository.findAll()).isEmpty();
  }

  @Test
  void givenDefaultCategoryShouldThrowExceptionAndKeepIt() {
    final Category defaultCategory = Category.createDefault();
    final CategoryRepository repository = new InMemoryCategoryRepository(defaultCategory);
    final EditCategoryUseCase useCase = new EditCategoryUseCase(repository);
    final EditCategoryCommand command = command(CategoryId.DEFAULT, NEW_NAME, NEW_DESCRIPTION);
    assertThatIllegalStateException().isThrownBy(() -> useCase.execute(command));
    assertThat(repository.findAll())
        .usingRecursiveFieldByFieldElementComparator()
        .containsExactly(defaultCategory);
  }

  @Test
  void givenInvalidNameShouldThrowExceptionAndKeepCategory() {
    final Category category = category(ID);
    final CategoryRepository repository = new InMemoryCategoryRepository(category);
    final EditCategoryUseCase useCase = new EditCategoryUseCase(repository);
    final EditCategoryCommand command = command(ID, "", NEW_DESCRIPTION);
    assertThatIllegalArgumentException().isThrownBy(() -> useCase.execute(command));
    assertThat(repository.findAll())
        .usingRecursiveFieldByFieldElementComparator()
        .containsExactly(category);
  }

  private static Category category(CategoryId id) {
    return Category.restore(
        id,
        new CategoryName("Casa"),
        new CategoryDescription("Contas da casa"),
        Appearance.DEFAULT);
  }

  private static EditCategoryCommand command(CategoryId id, String name, String description) {
    return new EditCategoryCommand(
        id.value(),
        name,
        description,
        NEW_APPEARANCE.icon(),
        NEW_APPEARANCE.color(),
        NEW_APPEARANCE.saturation(),
        NEW_APPEARANCE.brightness());
  }
}
