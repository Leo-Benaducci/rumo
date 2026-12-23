package br.com.lbenaducci.rumo.features.category.application.usecases.delete;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Appearance;
import br.com.lbenaducci.rumo.features.category.domain.models.entities.Category;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryId;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryName;
import br.com.lbenaducci.rumo.features.category.domain.repositories.CategoryRepository;
import br.com.lbenaducci.rumo.features.category.infrastructure.persistence.repositories.InMemoryCategoryRepository;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

class DeleteCategoryUseCaseTest {
  @Test
  void givenExistingCategoryShouldDeleteOnlyIt() {
    final Category home = category("Casa");
    final Category market = category("Mercado");
    final CategoryRepository repository = new InMemoryCategoryRepository(home, market);
    new DeleteCategoryUseCase(repository).execute(new DeleteCategoryCommand(home.id().value()));
    assertThat(repository.findAll()).containsExactly(market);
  }

  @Test
  void givenUnknownIdShouldThrowExceptionAndDeleteNothing() {
    final Category home = category("Casa");
    final CategoryRepository repository = new InMemoryCategoryRepository(home);
    final DeleteCategoryUseCase useCase = new DeleteCategoryUseCase(repository);
    final DeleteCategoryCommand command = new DeleteCategoryCommand(CategoryId.generate().value());
    assertThatExceptionOfType(NoSuchElementException.class)
        .isThrownBy(() -> useCase.execute(command))
        .withMessage("Category not found");
    assertThat(repository.findAll()).containsExactly(home);
  }

  @Test
  void givenDefaultCategoryShouldThrowExceptionAndKeepIt() {
    final Category defaultCategory = Category.createDefault();
    final CategoryRepository repository = new InMemoryCategoryRepository(defaultCategory);
    final DeleteCategoryUseCase useCase = new DeleteCategoryUseCase(repository);
    final DeleteCategoryCommand command = new DeleteCategoryCommand(CategoryId.DEFAULT.value());
    assertThatIllegalStateException()
        .isThrownBy(() -> useCase.execute(command))
        .withMessage("Default category cannot be deleted");
    assertThat(repository.findAll()).containsExactly(defaultCategory);
  }

  private static Category category(String name) {
    return Category.restore(
        CategoryId.generate(), new CategoryName(name), null, Appearance.DEFAULT);
  }
}
