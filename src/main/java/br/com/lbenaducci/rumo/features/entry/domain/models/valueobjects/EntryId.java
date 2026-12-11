package br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects;

import com.github.f4b6a3.uuid.UuidCreator;
import java.util.Objects;
import java.util.UUID;

public class EntryId {
  private final UUID value;

  private EntryId(UUID value) {
    this.value = Objects.requireNonNull(value, "UUID must not be null");
    if (value.version() != 7) {
      throw new IllegalArgumentException("UUID must be version 7");
    }
    if (value.variant() != 2) {
      throw new IllegalArgumentException("UUID must be variant 2");
    }
  }

  public static EntryId generate() {
    return new EntryId(UuidCreator.getTimeOrderedEpoch());
  }

  public static EntryId with(UUID value) {
    return new EntryId(value);
  }

  public UUID value() {
    return value;
  }

  @Override
  public final boolean equals(Object o) {
    if (!(o instanceof EntryId entryId)) return false;

    return value.equals(entryId.value);
  }

  @Override
  public int hashCode() {
    return value.hashCode();
  }
}
