package br.com.lbenaducci.rumo.features.category.application.usecases.edit;

import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Appearance;
import br.com.lbenaducci.rumo.features.category.domain.models.entities.Category;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryDescription;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryId;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryName;
import br.com.lbenaducci.rumo.features.category.domain.repositories.CategoryRepository;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

public final class EditCategoryUseCase {
  private final CategoryRepository repository;

  public EditCategoryUseCase(CategoryRepository repository) {
    this.repository = Objects.requireNonNull(repository, "Category repository cannot be null");
  }

  public void execute(EditCategoryCommand command) {
    final CategoryId id = new CategoryId(command.id());
    final Category category =
        repository.findById(id).orElseThrow(() -> new NoSuchElementException("Category not found"));
    final CategoryName name = new CategoryName(command.name());
    final CategoryDescription description =
        Optional.ofNullable(command.description()).map(CategoryDescription::new).orElse(null);
    final Appearance appearance =
        new Appearance(command.icon(), command.color(), command.saturation(), command.brightness());
    category.edit(name, description, appearance);
    repository.save(category);
  }
}
