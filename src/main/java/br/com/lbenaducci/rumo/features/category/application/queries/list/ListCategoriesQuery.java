package br.com.lbenaducci.rumo.features.category.application.queries.list;

import br.com.lbenaducci.rumo.features.category.domain.repositories.CategoryRepository;
import java.util.List;
import java.util.Objects;

public final class ListCategoriesQuery {
  private final CategoryRepository repository;

  public ListCategoriesQuery(final CategoryRepository repository) {
    this.repository = Objects.requireNonNull(repository, "Category repository cannot be null");
  }

  public List<CategoryResult> execute() {
    return repository.findAll().stream().map(CategoryResult::new).toList();
  }
}
