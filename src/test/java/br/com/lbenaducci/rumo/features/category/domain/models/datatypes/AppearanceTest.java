package br.com.lbenaducci.rumo.features.category.domain.models.datatypes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class AppearanceTest {
  @Nested
  class Constructor {
    @Test
    void givenNullIconShouldThrowException() {
      assertThatNullPointerException()
          .isThrownBy(() -> new Appearance(null, Color.GRAY, Saturation.REGULAR, Brightness.NORMAL))
          .withMessage("Appearance icon cannot be null");
    }

    @Test
    void givenNullColorShouldThrowException() {
      assertThatNullPointerException()
          .isThrownBy(
              () -> new Appearance(Icon.ELLIPSIS, null, Saturation.REGULAR, Brightness.NORMAL))
          .withMessage("Appearance color cannot be null");
    }

    @Test
    void givenNullSaturationShouldThrowException() {
      assertThatNullPointerException()
          .isThrownBy(() -> new Appearance(Icon.ELLIPSIS, Color.GRAY, null, Brightness.NORMAL))
          .withMessage("Appearance saturation cannot be null");
    }

    @Test
    void givenNullBrightnessShouldThrowException() {
      assertThatNullPointerException()
          .isThrownBy(() -> new Appearance(Icon.ELLIPSIS, Color.GRAY, Saturation.REGULAR, null))
          .withMessage("Appearance brightness cannot be null");
    }

    @Test
    void givenValidFieldsShouldInstantiate() {
      final Appearance result =
          new Appearance(Icon.ELLIPSIS, Color.GRAY, Saturation.VIVID, Brightness.DARK);
      assertThat(result.icon()).isEqualTo(Icon.ELLIPSIS);
      assertThat(result.color()).isEqualTo(Color.GRAY);
      assertThat(result.saturation()).isEqualTo(Saturation.VIVID);
      assertThat(result.brightness()).isEqualTo(Brightness.DARK);
    }
  }

  @Nested
  class Default {
    @Test
    void shouldKeepFixedValue() {
      final Icon expectedIcon = Icon.ELLIPSIS;
      final Color expectedColor = Color.GRAY;
      final Saturation expectedSaturation = Saturation.REGULAR;
      final Brightness expectedBrightness = Brightness.NORMAL;
      final Appearance result = Appearance.DEFAULT;
      assertThat(result.icon()).isEqualTo(expectedIcon);
      assertThat(result.color()).isEqualTo(expectedColor);
      assertThat(result.saturation()).isEqualTo(expectedSaturation);
      assertThat(result.brightness()).isEqualTo(expectedBrightness);
    }
  }

  @Nested
  class Equals {
    @Test
    void givenSameFieldsShouldBeEqual() {
      final Appearance first =
          new Appearance(Icon.ELLIPSIS, Color.GRAY, Saturation.REGULAR, Brightness.NORMAL);
      final Appearance second =
          new Appearance(Icon.ELLIPSIS, Color.GRAY, Saturation.REGULAR, Brightness.NORMAL);
      assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
    }

    @Test
    void givenDifferentFieldShouldNotBeEqual() {
      final Appearance first =
          new Appearance(Icon.ELLIPSIS, Color.GRAY, Saturation.REGULAR, Brightness.NORMAL);
      final Appearance second =
          new Appearance(Icon.ELLIPSIS, Color.GRAY, Saturation.REGULAR, Brightness.DARK);
      assertThat(first).isNotEqualTo(second);
    }
  }
}
