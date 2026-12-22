package br.com.lbenaducci.rumo.features.category.domain.models.datatypes;

import java.util.Objects;

public record Appearance(Icon icon, Color color, Saturation saturation, Brightness brightness) {
  public static final Appearance DEFAULT =
      new Appearance(Icon.ELLIPSIS, Color.GRAY, Saturation.REGULAR, Brightness.NORMAL);

  public Appearance {
    Objects.requireNonNull(icon, "Appearance icon cannot be null");
    Objects.requireNonNull(color, "Appearance color cannot be null");
    Objects.requireNonNull(saturation, "Appearance saturation cannot be null");
    Objects.requireNonNull(brightness, "Appearance brightness cannot be null");
  }
}
