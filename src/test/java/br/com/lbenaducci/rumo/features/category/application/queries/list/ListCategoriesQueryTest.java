package br.com.lbenaducci.rumo.features.category.application.queries.list;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Appearance;
import br.com.lbenaducci.rumo.features.category.domain.models.entities.Category;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryId;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryName;
import br.com.lbenaducci.rumo.features.category.domain.repositories.CategoryRepository;
import br.com.lbenaducci.rumo.features.category.infrastructure.persistence.repositories.InMemoryCategoryRepository;
import java.util.List;
import org.junit.jupiter.api.Test;

class ListCategoriesQueryTest {
  @Test
  void givenEmptyRepositoryShouldReturnEmptyList() {
    final CategoryRepository repository = new InMemoryCategoryRepository();
    final List<CategoryResult> result = new ListCategoriesQuery(repository).execute();
    assertThat(result).isEmpty();
  }

  @Test
  void givenCategoriesShouldReturnAllInRepositoryOrder() {
    final Category market = category("Mercado");
    final Category home = category("Casa");
    final CategoryRepository repository = new InMemoryCategoryRepository(market, home);
    final List<CategoryResult> result = new ListCategoriesQuery(repository).execute();
    assertThat(result).containsExactly(new CategoryResult(market), new CategoryResult(home));
  }

  private static Category category(String name) {
    return Category.restore(
        CategoryId.generate(), new CategoryName(name), null, Appearance.DEFAULT);
  }
}
