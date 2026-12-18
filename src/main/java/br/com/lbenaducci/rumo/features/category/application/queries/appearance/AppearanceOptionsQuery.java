package br.com.lbenaducci.rumo.features.category.application.queries.appearance;

import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Brightness;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Color;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Icon;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Saturation;
import java.util.List;

public final class AppearanceOptionsQuery {
  public AppearanceOptionsResult execute() {
    return new AppearanceOptionsResult(
        List.of(Icon.values()),
        List.of(Color.values()),
        List.of(Saturation.values()),
        List.of(Brightness.values()));
  }
}
