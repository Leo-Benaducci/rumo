package br.com.lbenaducci.rumo.features.category.application.usecases.create;

import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Appearance;
import br.com.lbenaducci.rumo.features.category.domain.models.entities.Category;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryDescription;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryName;
import br.com.lbenaducci.rumo.features.category.domain.repositories.CategoryRepository;
import java.util.Objects;
import java.util.Optional;

public final class CreateCategoryUseCase {
  private final CategoryRepository repository;

  public CreateCategoryUseCase(CategoryRepository repository) {
    this.repository = Objects.requireNonNull(repository, "Category repository cannot be null");
  }

  public CreateCategoryOutcome execute(CreateCategoryCommand command) {
    final CategoryName name = new CategoryName(command.name());
    final CategoryDescription description =
        Optional.ofNullable(command.description()).map(CategoryDescription::new).orElse(null);
    final Appearance appearance =
        new Appearance(command.icon(), command.color(), command.saturation(), command.brightness());
    final Category category = Category.create(name, description, appearance);
    repository.save(category);
    return new CreateCategoryOutcome(category.id().value());
  }
}
