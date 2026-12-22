package br.com.lbenaducci.rumo.features.category.infrastructure.persistence.repositories;

import br.com.lbenaducci.rumo.features.category.domain.models.entities.Category;
import br.com.lbenaducci.rumo.features.category.domain.repositories.CategoryRepository;
import java.util.List;

public final class InMemoryCategoryRepository implements CategoryRepository {
  private final List<Category> categories;

  public InMemoryCategoryRepository(Category... categories) {
    this.categories = List.of(categories);
  }

  @Override
  public List<Category> findAll() {
    return categories;
  }
}
