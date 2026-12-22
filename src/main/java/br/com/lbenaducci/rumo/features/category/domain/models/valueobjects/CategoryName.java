package br.com.lbenaducci.rumo.features.category.domain.models.valueobjects;

import java.text.Normalizer;
import java.util.Objects;
import java.util.regex.Pattern;

public record CategoryName(String value) {
  private static final int MIN_LENGTH = 2;
  private static final int MAX_LENGTH = 30;
  private static final Pattern PATTERN =
      Pattern.compile("^[\\p{L}0-9]+(?:-[\\p{L}0-9]+)*(?: [\\p{L}0-9]+(?:-[\\p{L}0-9]+)*)*$");
  public static final CategoryName DEFAULT = new CategoryName("Others");

  public CategoryName {
    Objects.requireNonNull(value, "CategoryName cannot be null");
    value = Normalizer.normalize(value.trim(), Normalizer.Form.NFC);
    if (value.isEmpty()) {
      throw new IllegalArgumentException("CategoryName cannot be empty");
    }
    if (value.length() < MIN_LENGTH) {
      throw new IllegalArgumentException(
          "CategoryName cannot be shorter than %d characters".formatted(MIN_LENGTH));
    }
    if (value.length() > MAX_LENGTH) {
      throw new IllegalArgumentException(
          "CategoryName cannot be longer than %d characters".formatted(MAX_LENGTH));
    }
    if (!PATTERN.matcher(value).matches()) {
      throw new IllegalArgumentException(
          "CategoryName must be letters, numbers, dashes and spaces");
    }
  }
}
