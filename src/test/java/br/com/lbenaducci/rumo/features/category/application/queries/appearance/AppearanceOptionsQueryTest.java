package br.com.lbenaducci.rumo.features.category.application.queries.appearance;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Brightness;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Color;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Icon;
import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Saturation;
import org.junit.jupiter.api.Test;

class AppearanceOptionsQueryTest {
  private final AppearanceOptionsQuery useCase = new AppearanceOptionsQuery();

  @Test
  void shouldListAllAppearanceOptions() {
    final AppearanceOptionsResult options = useCase.execute();
    assertThat(options.icons()).containsExactly(Icon.values());
    assertThat(options.colors()).containsExactly(Color.values());
    assertThat(options.saturationLevels())
        .containsExactly(Saturation.MUTED, Saturation.REGULAR, Saturation.VIVID);
    assertThat(options.brightnessLevels())
        .containsExactly(Brightness.LIGHT, Brightness.NORMAL, Brightness.DARK);
  }
}
