package br.com.lbenaducci.rumo.features.category.domain.repositories;

import br.com.lbenaducci.rumo.features.category.domain.models.entities.Category;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryId;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository {
  List<Category> findAll();

  Optional<Category> findById(CategoryId id);

  boolean existsById(CategoryId id);

  void save(Category category);

  void deleteById(CategoryId id);
}
