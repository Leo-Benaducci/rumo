package br.com.lbenaducci.rumo.features.category.domain.models.entities;

import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Appearance;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryDescription;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryId;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryName;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

public final class Category {
  private final CategoryId id;
  private CategoryName name;
  @Nullable private CategoryDescription description;
  private Appearance appearance;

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

  public void edit(
      final CategoryName name,
      @Nullable final CategoryDescription description,
      final Appearance appearance) {
    if (isDefault()) {
      throw new IllegalStateException("Default category cannot be edited");
    }
    Objects.requireNonNull(name, "Category name cannot be null");
    Objects.requireNonNull(appearance, "Category appearance cannot be null");
    this.name = name;
    this.description = description;
    this.appearance = appearance;
  }

  public boolean isDefault() {
    return id.equals(CategoryId.DEFAULT);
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
