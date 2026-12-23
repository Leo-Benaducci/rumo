package br.com.lbenaducci.rumo.features.category.application.usecases.edit;

import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Brightness;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Color;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Icon;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Saturation;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record EditCategoryCommand(
    UUID id,
    String name,
    @Nullable String description,
    Icon icon,
    Color color,
    Saturation saturation,
    Brightness brightness) {}
