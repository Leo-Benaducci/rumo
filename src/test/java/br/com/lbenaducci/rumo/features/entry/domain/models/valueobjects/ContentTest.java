package br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ContentTest {
  static final int MAX_LENGTH = 2000;
  static final String CONTENT = "Planning meeting with the team";
  static final String CONTENT_ALTERNATIVE = "Quarterly budget review";

  @Nested
  class With {
    @Test
    void givenValidTextShouldInstanceWithText() {
      final Content content = Content.with(CONTENT);
      assertEquals(CONTENT, content.value(), "Content should match");
    }

    @Test
    void givenNullShouldThrowException() {
      final String expectedMessage = "Content must not be null";
      final NullPointerException exception =
          assertThrows(
              NullPointerException.class, () -> Content.with(null), "Content should not be null");
      assertEquals(expectedMessage, exception.getMessage());
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n", " \r\n\t ", "\u00A0", "\u3000"})
    void givenEmptyOrBlankShouldThrowException(final String text) {
      final String expectedMessage = "Content must not be blank";
      final IllegalArgumentException exception =
          assertThrows(IllegalArgumentException.class, () -> Content.with(text), expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void givenTextWithLeadingAndTrailingWhitespaceShouldStripIt() {
      final Content content = Content.with(" \n\t\u00A0" + CONTENT + "\u00A0\r\n ");
      assertEquals(CONTENT, content.value(), "Leading and trailing whitespace should be stripped");
    }

    @Test
    void givenTextWithInnerLineBreaksShouldKeepThem() {
      final String text = "First line\nSecond line\r\n\tIndented item";
      final Content content = Content.with(text);
      assertEquals(text, content.value(), "Inner line breaks and tabs should be preserved");
    }

    @Test
    void givenDecomposedTextShouldNormalizeToComposedForm() {
      final String decomposed = "cafe\u0301 and nai\u0308ve re\u0301sume\u0301";
      final Content content = Content.with(decomposed);
      assertEquals(
          "caf\u00E9 and na\u00EFve r\u00E9sum\u00E9",
          content.value(),
          "Content should be normalized to NFC");
    }
  }

  @Nested
  class Length {
    @Test
    void givenTextWithMaxLengthShouldInstance() {
      final String text = "a".repeat(MAX_LENGTH);
      final Content content = Content.with(text);
      assertEquals(text, content.value(), "Content with max length should be accepted");
    }

    @Test
    void givenTextAboveMaxLengthShouldThrowException() {
      final String expectedMessage = "Content must have at most 2000 characters";
      final String text = "a".repeat(MAX_LENGTH + 1);
      final IllegalArgumentException exception =
          assertThrows(IllegalArgumentException.class, () -> Content.with(text), expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void givenTextWithMaxLengthSurroundedByWhitespaceShouldInstance() {
      final String text = "a".repeat(MAX_LENGTH);
      final Content content = Content.with("   " + text + "\n\n");
      assertEquals(text, content.value(), "Length should be counted after stripping");
    }

    @Test
    void givenDecomposedTextWithMaxLengthShouldInstance() {
      final String decomposed = "e\u0301".repeat(MAX_LENGTH);
      final Content content = Content.with(decomposed);
      assertEquals(
          "\u00E9".repeat(MAX_LENGTH), content.value(), "Length should be counted after NFC");
    }

    @Test
    void givenSupplementaryLettersWithMaxLengthShouldInstance() {
      final String cjkExtensionB = "\uD840\uDC00";
      final String text = cjkExtensionB.repeat(MAX_LENGTH);
      final Content content = Content.with(text);
      assertEquals(text, content.value(), "Length should be counted in code points");
    }
  }

  @Nested
  class Characters {
    @ParameterizedTest
    @ValueSource(
        strings = {
          "Meeting at 2pm: budget review ($1,500.00) \u2014 100% approved!",
          "Cost of \u20AC30; see \u00A7 2 of the contract\u2026 \u201Cok\u201D",
          "Server temperature reached 85\u00B0C",
          "First line\nSecond line\r\n\tIndented item",
          "Other languages: Reuni\u00F3n, \u0412\u0441\u0442\u0440\u0435\u0447\u0430, \u4F1A\u8B70, \u0627\u062C\u062A\u0645\u0627\u0639",
        })
    void givenTextWithValidCharactersShouldInstance(final String text) {
      final Content content = Content.with(text);
      assertEquals(text, content.value(), "Valid characters should be accepted");
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
          "Great day \uD83D\uDE00",
          "Task done \u2705",
          "Loved it \u2764\uFE0F",
          "Approved \uD83D\uDC4D\uD83C\uDFFD",
          "Trip to Brazil \uD83C\uDDE7\uD83C\uDDF7",
          "Step 1\uFE0F\u20E3",
          "Skin tone \uD83C\uDFFD alone",
          "Text with \u0000 null",
          "Text with \u0007 bell",
          "Text with \u001B escape",
          "Text with\u200Binvisible space",
          "Text with \uE000 private use",
          "Text with \uD800 lone surrogate",
        })
    void givenTextWithInvalidCharactersShouldThrowException(final String text) {
      final String expectedMessage = "Content must contain only valid characters";
      final IllegalArgumentException exception =
          assertThrows(IllegalArgumentException.class, () -> Content.with(text), expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }
  }

  @Nested
  @SuppressWarnings("SimplifiableAssertion")
  class Equals {
    @Test
    @SuppressWarnings("EqualsWithItself")
    void givenSameObjectShouldReturnTrue() {
      final Content content = Content.with(CONTENT);
      assertTrue(content.equals(content), "Should return true for same object");
    }

    @Test
    @SuppressWarnings("ConstantValue")
    void givenNullShouldReturnFalse() {
      final Content content = Content.with(CONTENT);
      assertFalse(content.equals(null), "Should return false for null");
    }

    @Test
    void givenDifferentTypeShouldReturnFalse() {
      final Content content = Content.with(CONTENT);
      assertFalse(content.equals(new Object()), "Should return false for different type");
    }

    @Test
    void givenSameClassWithDifferentTextShouldReturnFalse() {
      final Content content1 = Content.with(CONTENT);
      final Content content2 = Content.with(CONTENT_ALTERNATIVE);
      assertFalse(content1.equals(content2), "Should return false for different texts");
      assertFalse(content2.equals(content1), "equals should be symmetric");
    }

    @Test
    void givenSameClassWithSameTextShouldReturnTrue() {
      final Content content1 = Content.with(CONTENT);
      final Content content2 = Content.with(new String(CONTENT.toCharArray()));
      assertTrue(content1.equals(content2), "Should return true for same texts");
      assertTrue(content2.equals(content1), "equals should be symmetric");
    }

    @Test
    void givenComposedAndDecomposedFormsOfSameTextShouldReturnTrue() {
      final Content composed = Content.with("caf\u00E9");
      final Content decomposed = Content.with("cafe\u0301");
      assertTrue(composed.equals(decomposed), "Should return true for same text in NFC and NFD");
    }
  }

  @Nested
  class HashCode {
    @Test
    void givenTwoContentWithSameTextShouldReturnSameHashCode() {
      final Content content1 = Content.with(CONTENT);
      final Content content2 = Content.with(new String(CONTENT.toCharArray()));
      assertEquals(
          content1.hashCode(), content2.hashCode(), "Should return same hash code for same texts");
    }

    @Test
    void givenSelectedDifferentTextsShouldReturnDifferentHashCodes() {
      final Content content1 = Content.with(CONTENT);
      final Content content2 = Content.with(CONTENT_ALTERNATIVE);
      assertNotEquals(
          content1.hashCode(),
          content2.hashCode(),
          "Should return different hash codes for selected texts");
    }
  }

  @Nested
  class ToString {
    @Test
    void shouldReturnProperStringRepresentation() {
      final Content content = Content.with(CONTENT);
      assertEquals("Content{value=" + CONTENT + '}', content.toString());
    }
  }
}
