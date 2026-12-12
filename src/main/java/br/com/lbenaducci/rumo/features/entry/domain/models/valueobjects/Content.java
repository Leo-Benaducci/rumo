package br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects;

import java.text.Normalizer;
import java.util.Objects;

public final class Content {
  private static final int MAX_LENGTH = 2000;
  private static final int INVALID_TYPES =
      (1 << Character.CONTROL)
          | (1 << Character.FORMAT)
          | (1 << Character.PRIVATE_USE)
          | (1 << Character.SURROGATE)
          | (1 << Character.UNASSIGNED)
          | (1 << Character.ENCLOSING_MARK)
          | (1 << Character.LINE_SEPARATOR)
          | (1 << Character.PARAGRAPH_SEPARATOR);
  private final String value;

  private Content(String value) {
    this.value = value;
  }

  public static Content with(final String value) {
    Objects.requireNonNull(value, "Content must not be null");
    final String normalized = strip(Normalizer.normalize(value, Normalizer.Form.NFC));
    if (normalized.isEmpty()) {
      throw new IllegalArgumentException("Content must not be blank");
    }
    if (normalized.codePointCount(0, normalized.length()) > MAX_LENGTH) {
      throw new IllegalArgumentException("Content must have at most " + MAX_LENGTH + " characters");
    }
    if (!normalized.codePoints().allMatch(Content::isAllowed)) {
      throw new IllegalArgumentException("Content must contain only valid characters");
    }
    return new Content(normalized);
  }

  private static String strip(final String text) {
    int start = 0;
    int end = text.length();
    while (start < end && isBlank(text.charAt(start))) {
      start++;
    }
    while (end > start && isBlank(text.charAt(end - 1))) {
      end--;
    }
    return text.substring(start, end);
  }

  private static boolean isBlank(final char character) {
    return Character.isWhitespace(character) || Character.isSpaceChar(character);
  }

  private static boolean isAllowed(final int codePoint) {
    return isAllowedControl(codePoint) || (!isEmoji(codePoint) && !hasInvalidType(codePoint));
  }

  private static boolean isAllowedControl(final int codePoint) {
    return codePoint == '\n' || codePoint == '\r' || codePoint == '\t';
  }

  private static boolean isEmoji(final int codePoint) {
    return Character.isExtendedPictographic(codePoint)
        || Character.isEmojiPresentation(codePoint)
        || Character.isEmojiModifier(codePoint);
  }

  private static boolean hasInvalidType(final int codePoint) {
    return (INVALID_TYPES & (1 << Character.getType(codePoint))) != 0;
  }

  public String value() {
    return value;
  }

  @Override
  public boolean equals(final Object obj) {
    return obj instanceof Content content && value.equals(content.value);
  }

  @Override
  public int hashCode() {
    return value.hashCode();
  }

  @Override
  public String toString() {
    return "Content{value=" + value + '}';
  }
}
