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
    this.id = id;
    this.name = name;
    this.description = description;
    this.appearance = appearance;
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
