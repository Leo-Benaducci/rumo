package br.com.lbenaducci.rumo.features.category.application.usecases.delete;

import br.com.lbenaducci.rumo.features.category.domain.models.entities.Category;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryId;
import br.com.lbenaducci.rumo.features.category.domain.repositories.CategoryRepository;
import java.util.NoSuchElementException;
import java.util.Objects;

public final class DeleteCategoryUseCase {
  private final CategoryRepository repository;

  public DeleteCategoryUseCase(CategoryRepository repository) {
    this.repository = Objects.requireNonNull(repository, "Category repository cannot be null");
  }

  public void execute(DeleteCategoryCommand command) {
    final CategoryId id = new CategoryId(command.id());
    final Category category =
        repository.findById(id).orElseThrow(() -> new NoSuchElementException("Category not found"));
    if (category.isDefault()) {
      throw new IllegalStateException("Default category cannot be deleted");
    }
    repository.deleteById(id);
  }
}
