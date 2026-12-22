package br.com.lbenaducci.rumo.features.category.application.usecases.ensuredefault;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Appearance;
import br.com.lbenaducci.rumo.features.category.domain.models.entities.Category;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryId;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryName;
import br.com.lbenaducci.rumo.features.category.domain.repositories.CategoryRepository;
import br.com.lbenaducci.rumo.features.category.infrastructure.persistence.repositories.InMemoryCategoryRepository;
import org.junit.jupiter.api.Test;

class EnsureDefaultCategoryUseCaseTest {
  @Test
  void givenEmptyRepositoryShouldSaveDefaultCategory() {
    final CategoryRepository repository = new InMemoryCategoryRepository();
    new EnsureDefaultCategoryUseCase(repository).execute();
    assertThat(repository.findAll())
        .singleElement()
        .usingRecursiveComparison()
        .isEqualTo(Category.createDefault());
  }

  @Test
  void givenOnlyOtherCategoriesShouldAddDefaultCategory() {
    final Category home = category(CategoryId.generate(), "Casa");
    final CategoryRepository repository = new InMemoryCategoryRepository(home);
    new EnsureDefaultCategoryUseCase(repository).execute();
    assertThat(repository.findAll())
        .extracting(Category::id)
        .containsExactlyInAnyOrder(home.id(), CategoryId.DEFAULT);
  }

  @Test
  void givenExistingDefaultCategoryShouldKeepItUnchanged() {
    final Category renamed = category(CategoryId.DEFAULT, "Diversos");
    final CategoryRepository repository = new InMemoryCategoryRepository(renamed);
    new EnsureDefaultCategoryUseCase(repository).execute();
    assertThat(repository.findAll())
        .singleElement()
        .extracting(Category::name)
        .isEqualTo(renamed.name());
  }

  private static Category category(CategoryId id, String name) {
    return Category.restore(id, new CategoryName(name), null, Appearance.DEFAULT);
  }
}
