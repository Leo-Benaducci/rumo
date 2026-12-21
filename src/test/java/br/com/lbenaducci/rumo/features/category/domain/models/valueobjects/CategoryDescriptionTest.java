package br.com.lbenaducci.rumo.features.category.domain.models.valueobjects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class CategoryDescriptionTest {
  private static final String VALID_DESCRIPTION = "Gastos com mercado e farmácia";
  private static final String ONLY_TEXT_MESSAGE = "CategoryDescription must contain only text";

  @Nested
  class Constructor {
    @Test
    void givenNullShouldThrowException() {
      assertThatNullPointerException()
          .isThrownBy(() -> new CategoryDescription(null))
          .withMessage("CategoryDescription cannot be null");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "    ", "\n\n", " \r\n ", "\t"})
    void givenEmptyShouldThrowException(String value) {
      assertThatIllegalArgumentException()
          .isThrownBy(() -> new CategoryDescription(value))
          .withMessage("CategoryDescription cannot be empty");
    }

    @Test
    void givenTooLongDescriptionShouldThrowException() {
      assertThatIllegalArgumentException()
          .isThrownBy(() -> new CategoryDescription("a".repeat(201)))
          .withMessage("CategoryDescription cannot be longer than 200 characters");
    }

    @Test
    void givenMaxLengthShouldInstantiate() {
      final String description = "a".repeat(200);
      final CategoryDescription result = new CategoryDescription(description);
      assertThat(result.value()).isEqualTo(description);
    }

    @Test
    void givenMaxLengthInDecomposedFormShouldCountComposedCharacters() {
      final String decomposed = "e\u0301".repeat(200);
      final CategoryDescription result = new CategoryDescription(decomposed);
      assertThat(result.value()).hasSize(200);
    }

    @Test
    void givenMaxLengthWithSupplementaryLettersShouldCountCodePoints() {
      final String mathBoldA = Character.toString(0x1D400);
      final String description = mathBoldA.repeat(200);
      final CategoryDescription result = new CategoryDescription(description);
      assertThat(result.value()).isEqualTo(description);
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
          VALID_DESCRIPTION,
          "Conta de luz: 50% do total?",
          "Mercado, farmácia (e afins)!",
          "Ações & Investimentos #1",
          "R$ 100,00 por mês; \"fixo\" e 'variável'",
          "Linha 1\nLinha 2",
          "Parágrafo 1\n\nParágrafo 2",
          "Texto   com   espaços internos",
          "2027"
        })
    void givenValidDescriptionShouldInstantiate(String description) {
      final CategoryDescription result = new CategoryDescription(description);
      assertThat(result.value()).isEqualTo(description);
    }

    @ParameterizedTest
    @MethodSource("emojis")
    void givenEmojiShouldThrowException(String description) {
      assertThatIllegalArgumentException()
          .isThrownBy(() -> new CategoryDescription(description))
          .withMessage(ONLY_TEXT_MESSAGE);
    }

    static Stream<String> emojis() {
      return Stream.of(
          "Feliz " + Character.toString(0x1F600),
          "Amor " + Character.toString(0x2764),
          "Amor " + Character.toString(0x2764) + Character.toString(0xFE0F),
          "Ok " + Character.toString(0x1F44D) + Character.toString(0x1F3FD),
          "Família "
              + Character.toString(0x1F468)
              + Character.toString(0x200D)
              + Character.toString(0x1F469),
          "Número 1" + Character.toString(0xFE0F) + Character.toString(0x20E3),
          "Brasil " + Character.toString(0x1F1E7) + Character.toString(0x1F1F7));
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
          "Texto\tcom tab",
          "Texto\u0000nulo",
          "Texto\u0007sino",
          "Texto\u200Binvisível",
          "\uFEFFTexto com BOM",
          "Texto\uE000privado"
        })
    void givenControlOrInvisibleCharacterShouldThrowException(String description) {
      assertThatIllegalArgumentException()
          .isThrownBy(() -> new CategoryDescription(description))
          .withMessage(ONLY_TEXT_MESSAGE);
    }
  }

  @Nested
  class Normalization {
    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = {
          "'  Texto'|Texto",
          "'Texto  '|Texto",
          "'\n\nTexto\n\n'|Texto",
          "'  Linha 1\nLinha 2  '|'Linha 1\nLinha 2'"
        })
    void givenSurroundingWhitespaceShouldStrip(String description, String expected) {
      final CategoryDescription result = new CategoryDescription(description);
      assertThat(result.value()).isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Linha 1\r\nLinha 2", "Linha 1\rLinha 2"})
    void givenWindowsOrOldMacLineBreakShouldConvertToLineFeed(String description) {
      final CategoryDescription result = new CategoryDescription(description);
      assertThat(result.value()).isEqualTo("Linha 1\nLinha 2");
    }

    @ParameterizedTest
    @ValueSource(strings = {"A\n\n\nB", "A\n\n\n\n\nB", "A\r\n\r\n\r\nB"})
    void givenMoreThanOneBlankLineShouldCollapseToOne(String description) {
      final CategoryDescription result = new CategoryDescription(description);
      assertThat(result.value()).isEqualTo("A\n\nB");
    }

    @Test
    void givenDecomposedAccentShouldStoreComposedForm() {
      final String decomposed = "Cafe\u0301";
      final String composed = "Café";
      final CategoryDescription result = new CategoryDescription(decomposed);
      assertThat(result.value()).isEqualTo(composed).hasSize(4);
    }
  }

  @Nested
  class Equals {
    @Test
    void givenSameValueShouldBeEqual() {
      final CategoryDescription first = new CategoryDescription(VALID_DESCRIPTION);
      final CategoryDescription second = new CategoryDescription(VALID_DESCRIPTION);
      assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
    }

    @Test
    void givenDifferentValueShouldNotBeEqual() {
      final CategoryDescription first = new CategoryDescription(VALID_DESCRIPTION);
      final CategoryDescription second = new CategoryDescription("Outra descrição");
      assertThat(first).isNotEqualTo(second);
    }

    @Test
    void givenDifferentLineBreakStylesShouldBeEqual() {
      final CategoryDescription first = new CategoryDescription("Linha 1\r\nLinha 2");
      final CategoryDescription second = new CategoryDescription("Linha 1\nLinha 2");
      assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
    }
  }
}
