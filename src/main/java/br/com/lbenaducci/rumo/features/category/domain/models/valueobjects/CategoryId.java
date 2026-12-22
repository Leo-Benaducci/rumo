package br.com.lbenaducci.rumo.features.category.domain.models.valueobjects;

import com.github.f4b6a3.uuid.UuidCreator;
import java.util.Objects;
import java.util.UUID;

public record CategoryId(UUID value) {
  private static final int UUID_VERSION = 7;
  private static final int UUID_VARIANT = 2;
  public static final CategoryId DEFAULT =
      new CategoryId(UUID.fromString("01a29dce-8d66-745a-b016-c5f107182d18"));

  public CategoryId {
    Objects.requireNonNull(value, "CategoryId cannot be null");
    if (value.variant() != UUID_VARIANT) {
      throw new IllegalArgumentException("CategoryId must be a UUID with variant 2");
    }
    if (value.version() != UUID_VERSION) {
      throw new IllegalArgumentException("CategoryId must be a UUID v7");
    }
  }

  public static CategoryId generate() {
    return new CategoryId(UuidCreator.getTimeOrderedEpoch());
  }
}
