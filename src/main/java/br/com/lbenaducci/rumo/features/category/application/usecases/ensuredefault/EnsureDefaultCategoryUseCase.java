package br.com.lbenaducci.rumo.features.category.application.usecases.ensuredefault;

import br.com.lbenaducci.rumo.features.category.domain.models.entities.Category;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryId;
import br.com.lbenaducci.rumo.features.category.domain.repositories.CategoryRepository;
import java.util.Objects;

public final class EnsureDefaultCategoryUseCase {
  private final CategoryRepository repository;

  public EnsureDefaultCategoryUseCase(final CategoryRepository repository) {
    this.repository = Objects.requireNonNull(repository, "Category repository cannot be null");
  }

  public void execute() {
    if (repository.existsById(CategoryId.DEFAULT)) {
      return;
    }
    repository.save(Category.createDefault());
  }
}
