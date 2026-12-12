package br.com.lbenaducci.rumo.features.common.domain.models.valueobjects;

import com.github.f4b6a3.uuid.UuidCreator;
import java.util.Objects;
import java.util.UUID;

@SuppressWarnings("PMD.AbstractClassWithoutAbstractMethod")
public abstract class Id {
  private static final int UUID_VERSION = 7;
  private static final int UUID_VARIANT = 2;
  private final UUID value;

  protected Id(final UUID value) {
    validate(value);
    super();
    this.value = value;
  }

  protected static UUID newValue() {
    return UuidCreator.getTimeOrderedEpoch();
  }

  private static void validate(final UUID value) {
    Objects.requireNonNull(value, "UUID must not be null");
    if (value.version() != UUID_VERSION) {
      throw new IllegalArgumentException("UUID must be version " + UUID_VERSION);
    }
    if (value.variant() != UUID_VARIANT) {
      throw new IllegalArgumentException("UUID must be variant " + UUID_VARIANT);
    }
  }

  public final UUID value() {
    return value;
  }

  @Override
  @SuppressWarnings("EqualsGetClass")
  public final boolean equals(final Object obj) {
    return obj != null && getClass() == obj.getClass() && value.equals(((Id) obj).value);
  }

  @Override
  public final int hashCode() {
    return value.hashCode();
  }

  @Override
  public final String toString() {
    return getClass().getSimpleName() + "{value=" + value + '}';
  }
}
