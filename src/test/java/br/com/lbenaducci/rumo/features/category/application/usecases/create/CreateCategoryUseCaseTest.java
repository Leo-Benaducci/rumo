package br.com.lbenaducci.rumo.features.category.application.usecases.create;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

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
import org.junit.jupiter.api.Test;

class CreateCategoryUseCaseTest {
  private static final String NAME = "Casa";

  @Test
  void givenValidCommandShouldSaveCategoryWithAllFields() {
    final String description = "Contas da casa";
    final CategoryRepository repository = new InMemoryCategoryRepository();
    final CreateCategoryOutcome outcome =
        new CreateCategoryUseCase(repository).execute(command(NAME, description));
    final Category expected =
        Category.restore(
            new CategoryId(outcome.id()),
            new CategoryName(NAME),
            new CategoryDescription(description),
            new Appearance(Icon.ELLIPSIS, Color.GRAY, Saturation.VIVID, Brightness.DARK));
    assertThat(repository.findAll()).singleElement().usingRecursiveComparison().isEqualTo(expected);
  }

  @Test
  void givenCommandWithoutDescriptionShouldSaveCategoryWithoutDescription() {
    final CategoryRepository repository = new InMemoryCategoryRepository();
    new CreateCategoryUseCase(repository).execute(command(NAME, null));
    assertThat(repository.findAll()).singleElement().extracting(Category::description).isNull();
  }

  @Test
  void givenInvalidNameShouldNotSaveCategory() {
    final CategoryRepository repository = new InMemoryCategoryRepository();
    final CreateCategoryUseCase useCase = new CreateCategoryUseCase(repository);
    final CreateCategoryCommand command = command("", null);
    assertThatIllegalArgumentException().isThrownBy(() -> useCase.execute(command));
    assertThat(repository.findAll()).isEmpty();
  }

  private static CreateCategoryCommand command(String name, String description) {
    return new CreateCategoryCommand(
        name, description, Icon.ELLIPSIS, Color.GRAY, Saturation.VIVID, Brightness.DARK);
  }
}
