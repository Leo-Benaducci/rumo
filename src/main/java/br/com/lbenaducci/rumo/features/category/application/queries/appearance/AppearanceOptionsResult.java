package br.com.lbenaducci.rumo.features.category.application.queries.appearance;

import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Brightness;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Color;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Icon;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Saturation;
import java.util.List;

public record AppearanceOptionsResult(
    List<Icon> icons,
    List<Color> colors,
    List<Saturation> saturationLevels,
    List<Brightness> brightnessLevels) {
  public AppearanceOptionsResult {
    icons = List.copyOf(icons);
    colors = List.copyOf(colors);
    saturationLevels = List.copyOf(saturationLevels);
    brightnessLevels = List.copyOf(brightnessLevels);
  }
}
