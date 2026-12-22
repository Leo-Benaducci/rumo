package br.com.lbenaducci.rumo.features.category.domain.models.valueobjects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class CategoryNameTest {
  private static final String VALID_NAME = "Casa";

  @Nested
  class Constructor {
    @Test
    void givenNullShouldThrowException() {
      assertThatNullPointerException()
          .isThrownBy(() -> new CategoryName(null))
          .withMessage("CategoryName cannot be null");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "    "})
    void givenEmptyShouldThrowException(String value) {
      assertThatIllegalArgumentException()
          .isThrownBy(() -> new CategoryName(value))
          .withMessage("CategoryName cannot be empty");
    }

    @Test
    void givenTooShortNameShouldThrowException() {
      assertThatIllegalArgumentException()
          .isThrownBy(() -> new CategoryName("A"))
          .withMessage("CategoryName cannot be shorter than 2 characters");
    }

    @Test
    void givenTooLongNameShouldThrowException() {
      assertThatIllegalArgumentException()
          .isThrownBy(() -> new CategoryName("a".repeat(31)))
          .withMessage("CategoryName cannot be longer than 30 characters");
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
          "-Casa",
          "Casa-",
          "Bem--estar",
          "Casa - Contas",
          "Casa  Nova",
          "Casa\tNova",
          "Casa\u00a0Nova",
          "Casa_Nova",
          "Casa!"
        })
    void givenInvalidPatternShouldThrowException(String value) {
      assertThatIllegalArgumentException()
          .isThrownBy(() -> new CategoryName(value))
          .withMessage("CategoryName must be letters, numbers, dashes and spaces");
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
          VALID_NAME,
          "Casa Nova",
          "Saúde",
          "Educação",
          "Bem-estar",
          "Pet-shop 24h",
          "Viagem 2027",
          "2027",
          "AB",
          "Nome da categoria muito grande"
        })
    void givenValidNameShouldInstantiate(String name) {
      final CategoryName result = new CategoryName(name);
      assertThat(result.value()).isEqualTo(name);
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = {"'  Casa'|Casa", "'Casa  '|Casa", "'  Casa Nova  '|Casa Nova", "'\tCasa\n'|Casa"})
    void givenSurroundingWhitespaceShouldStrip(String name, String expected) {
      final CategoryName result = new CategoryName(name);
      assertThat(result.value()).isEqualTo(expected);
    }

    @Test
    void givenDecomposedAccentShouldStoreComposedForm() {
      final String decomposed = "Cafe\u0301";
      final String composed = "Café";
      final CategoryName result = new CategoryName(decomposed);
      assertThat(result.value()).isEqualTo(composed).hasSize(4);
    }
  }

  @Nested
  class Default {
    @Test
    void shouldKeepFixedValue() {
      final String expected = "Others";
      assertThat(CategoryName.DEFAULT.value()).isEqualTo(expected);
    }
  }

  @Nested
  class Equals {
    @Test
    void givenSameValueShouldBeEqual() {
      final CategoryName first = new CategoryName(VALID_NAME);
      final CategoryName second = new CategoryName(VALID_NAME);
      assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
    }

    @Test
    void givenDifferentValueShouldNotBeEqual() {
      final CategoryName first = new CategoryName(VALID_NAME);
      final CategoryName second = new CategoryName("Casa Nova");
      assertThat(first).isNotEqualTo(second);
    }

    @Test
    void givenValueWithDifferentCaseShouldNotBeEqual() {
      final CategoryName first = new CategoryName(VALID_NAME);
      final CategoryName second = new CategoryName("casa");
      assertThat(first).isNotEqualTo(second);
    }
  }
}
