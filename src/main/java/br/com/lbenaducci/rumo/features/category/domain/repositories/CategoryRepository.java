package br.com.lbenaducci.rumo.features.category.domain.repositories;

import br.com.lbenaducci.rumo.features.category.domain.models.entities.Category;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryId;
import java.util.List;

public interface CategoryRepository {
  List<Category> findAll();

  boolean existsById(CategoryId id);

  void save(Category category);
}
