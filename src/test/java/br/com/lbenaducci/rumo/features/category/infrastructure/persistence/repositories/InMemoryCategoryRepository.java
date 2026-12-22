package br.com.lbenaducci.rumo.features.category.infrastructure.persistence.repositories;

import br.com.lbenaducci.rumo.features.category.domain.models.entities.Category;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryId;
import br.com.lbenaducci.rumo.features.category.domain.repositories.CategoryRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class InMemoryCategoryRepository implements CategoryRepository {
  private final Map<CategoryId, Category> categories = new LinkedHashMap<>();

  public InMemoryCategoryRepository(Category... categories) {
    for (final Category category : categories) {
      this.categories.put(category.id(), category);
    }
  }

  @Override
  public List<Category> findAll() {
    return List.copyOf(categories.values());
  }

  @Override
  public boolean existsById(CategoryId id) {
    return categories.containsKey(id);
  }

  @Override
  public void save(Category category) {
    categories.put(category.id(), category);
  }
}
