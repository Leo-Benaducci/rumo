package br.com.lbenaducci.rumo.features.common.domain.models.valueobjects;

import com.github.f4b6a3.uuid.UuidCreator;
import java.util.Objects;
import java.util.UUID;

/**
 * Identity of an entity: a UUID v7 with the RFC variant. Each entity has its own subclass, so ids
 * of different entities are never equal, even with the same UUID.
 *
 * <p>Abstract without abstract methods on purpose: it only exists to be extended, never to be
 * instantiated directly.
 */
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

  /**
   * Compares the concrete class on purpose: with {@code instanceof Id}, an EntryId and an
   * EntryBatchId holding the same UUID would be equal.
   */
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
