package br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects;

import com.github.f4b6a3.uuid.UuidCreator;
import java.util.Objects;
import java.util.UUID;

public final class EntryId {
  private static final int UUID_VERSION = 7;
  private static final int UUID_VARIANT = 2;
  private final UUID value;

  private EntryId(UUID value) {
    this.value = value;
  }

  public static EntryId generate() {
    return with(UuidCreator.getTimeOrderedEpoch());
  }

  public static EntryId with(final UUID value) {
    Objects.requireNonNull(value, "UUID must not be null");
    if (value.version() != UUID_VERSION) {
      throw new IllegalArgumentException("UUID must be version " + UUID_VERSION);
    }
    if (value.variant() != UUID_VARIANT) {
      throw new IllegalArgumentException("UUID must be variant " + UUID_VARIANT);
    }
    return new EntryId(value);
  }

  public UUID value() {
    return value;
  }

  @Override
  public boolean equals(final Object obj) {
    return obj instanceof EntryId entryId && value.equals(entryId.value);
  }

  @Override
  public int hashCode() {
    return value.hashCode();
  }

  @Override
  public String toString() {
    return "EntryId{value=" + value + '}';
  }
}
