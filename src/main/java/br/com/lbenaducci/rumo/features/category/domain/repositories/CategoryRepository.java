package br.com.lbenaducci.rumo.features.category.domain.repositories;

import br.com.lbenaducci.rumo.features.category.domain.models.entities.Category;
import java.util.List;

@SuppressWarnings("PMD.ImplicitFunctionalInterface")
public interface CategoryRepository {
  List<Category> findAll();
}
