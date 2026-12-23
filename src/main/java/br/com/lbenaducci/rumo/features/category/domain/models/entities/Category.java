package br.com.lbenaducci.rumo.features.category.domain.models.entities;

import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Appearance;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryDescription;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryId;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryName;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

public final class Category {
  private final CategoryId id;
  private final CategoryName name;
  @Nullable private final CategoryDescription description;
  private final Appearance appearance;

  private Category(
      final CategoryId id,
      final CategoryName name,
      @Nullable final CategoryDescription description,
      final Appearance appearance) {
    this.id = Objects.requireNonNull(id, "Category id cannot be null");
    this.name = Objects.requireNonNull(name, "Category name cannot be null");
    this.description = description;
    this.appearance = Objects.requireNonNull(appearance, "Category appearance cannot be null");
  }

  public static Category create(
      final CategoryName name,
      @Nullable final CategoryDescription description,
      final Appearance appearance) {
    return new Category(CategoryId.generate(), name, description, appearance);
  }

  public static Category restore(
      final CategoryId id,
      final CategoryName name,
      @Nullable final CategoryDescription description,
      final Appearance appearance) {
    return new Category(id, name, description, appearance);
  }

  public static Category createDefault() {
    return new Category(CategoryId.DEFAULT, CategoryName.DEFAULT, null, Appearance.DEFAULT);
  }

  public CategoryId id() {
    return id;
  }

  public CategoryName name() {
    return name;
  }

  @Nullable
  public CategoryDescription description() {
    return description;
  }

  public Appearance appearance() {
    return appearance;
  }

  @Override
  public boolean equals(Object o) {
    return o instanceof Category category && Objects.equals(id, category.id);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(id);
  }
}
