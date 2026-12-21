package br.com.lbenaducci.rumo.features.category.domain.models.valueobjects;

import java.text.Normalizer;
import java.util.Objects;
import java.util.regex.Pattern;

public record CategoryDescription(String value) {
  private static final int MAX_LENGTH = 200;
  private static final int LINE_FEED = '\n';
  private static final int EMOJI_VARIATION_SELECTOR = 0xFE0F;
  private static final Pattern NON_UNIX_LINE_BREAK = Pattern.compile("\r\n?");
  private static final Pattern EXCESSIVE_BLANK_LINES = Pattern.compile("\n{3,}");

  public CategoryDescription {
    Objects.requireNonNull(value, "CategoryDescription cannot be null");
    value = NON_UNIX_LINE_BREAK.matcher(value).replaceAll("\n");
    value = Normalizer.normalize(value, Normalizer.Form.NFC).strip();
    value = EXCESSIVE_BLANK_LINES.matcher(value).replaceAll("\n\n");
    if (value.isEmpty()) {
      throw new IllegalArgumentException("CategoryDescription cannot be empty");
    }
    if (value.codePointCount(0, value.length()) > MAX_LENGTH) {
      throw new IllegalArgumentException(
          "CategoryDescription cannot be longer than %d characters".formatted(MAX_LENGTH));
    }
    if (!value.codePoints().allMatch(CategoryDescription::isText)) {
      throw new IllegalArgumentException("CategoryDescription must contain only text");
    }
  }

  private static boolean isText(int codePoint) {
    if (codePoint == LINE_FEED) {
      return true;
    }
    if (isEmoji(codePoint)) {
      return false;
    }
    return switch (Character.getType(codePoint)) {
      case Character.CONTROL,
          Character.FORMAT,
          Character.PRIVATE_USE,
          Character.SURROGATE,
          Character.UNASSIGNED ->
          false;
      default -> true;
    };
  }

  private static boolean isEmoji(int codePoint) {
    return codePoint == EMOJI_VARIATION_SELECTOR
        || Character.isExtendedPictographic(codePoint)
        || Character.isEmojiPresentation(codePoint);
  }
}
