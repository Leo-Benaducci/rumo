package br.com.lbenaducci.rumo.features.category.application.queries.list;

import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Brightness;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Color;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Icon;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Saturation;
import br.com.lbenaducci.rumo.features.category.domain.models.entities.Category;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryDescription;
import java.util.Optional;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record CategoryResult(
    UUID id,
    String name,
    @Nullable String description,
    Icon icon,
    Color color,
    Saturation saturation,
    Brightness brightness) {
  public CategoryResult(final Category category) {
    this(
        category.id().value(),
        category.name().value(),
        Optional.ofNullable(category.description()).map(CategoryDescription::value).orElse(null),
        category.appearance().icon(),
        category.appearance().color(),
        category.appearance().saturation(),
        category.appearance().brightness());
  }
}
