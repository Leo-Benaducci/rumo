package br.com.lbenaducci.rumo.features.common.domain.models.valueobjects;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Contract every {@link Id} must fulfill. Each concrete id has a test class that extends this one
 * and tells how to build it.
 */
public abstract class IdTest<T extends Id> {
  static final UUID UUID_V7_ALTERNATIVE = UUID.fromString("01a26532-e643-77fc-bcb2-b038c7804e68");
  static final UUID UUID_V7 = UUID.fromString("01a26526-9796-71a0-ad4b-b87a2bb13f12");

  protected abstract T generate();

  protected abstract T with(UUID value);

  protected abstract String typeName();

  @Nested
  class Generate {
    @Test
    void shouldGenerateUUIDv7WithRfcVariant() {
      final int expectedVersion = 7;
      final int expectedVariant = 2;
      final T id = generate();
      assertEquals(expectedVersion, id.value().version(), "UUID version should be 7");
      assertEquals(expectedVariant, id.value().variant(), "UUID variant should be 2");
    }

    @Test
    void whenGenerateTwoTimesShouldReturnDifferentValues() {
      final T id1 = generate();
      final T id2 = generate();
      assertNotEquals(id1.value(), id2.value(), "UUIDs should be different");
    }
  }

  @Nested
  class With {
    @Test
    void givenUUIDv7WithRfcVariantShouldInstanceWithUUID() {
      final T id = with(UUID_V7);
      assertEquals(UUID_V7, id.value(), "UUID should match");
    }

    @Test
    void givenUUIDv7WithNonRfcVariantShouldThrowException() {
      final String expectedMessage = "UUID must be variant 2";
      final UUID uuid = UUID.fromString("56c1d140-d74a-7929-21d1-40d74ad929c6");
      assertEquals(7, uuid.version());
      assertEquals(0, uuid.variant());
      final IllegalArgumentException exception =
          assertThrows(IllegalArgumentException.class, () -> with(uuid), expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void givenUUIDv4ShouldThrowException() {
      final String expectedMessage = "UUID must be version 7";
      final UUID uuid = UUID.fromString("56c1d140-d74a-4929-81d1-40d74ad929c6");
      final IllegalArgumentException exception =
          assertThrows(IllegalArgumentException.class, () -> with(uuid), expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void givenNullShouldThrowException() {
      final String expectedMessage = "UUID must not be null";
      final NullPointerException exception =
          assertThrows(NullPointerException.class, () -> with(null), "UUID should not be null");
      assertEquals(expectedMessage, exception.getMessage());
    }
  }

  @Nested
  @SuppressWarnings("SimplifiableAssertion")
  class Equals {
    @Test
    @SuppressWarnings("EqualsWithItself")
    void givenSameObjectShouldReturnTrue() {
      final T id = with(UUID_V7);
      assertTrue(id.equals(id), "Should return true for same object");
    }

    @Test
    @SuppressWarnings("ConstantValue")
    void givenNullShouldReturnFalse() {
      final T id = with(UUID_V7);
      assertFalse(id.equals(null), "Should return false for null");
    }

    @Test
    void givenDifferentTypeShouldReturnFalse() {
      final T id = with(UUID_V7);
      assertFalse(id.equals(new Object()), "Should return false for different type");
    }

    @Test
    void givenAnotherIdTypeWithSameUUIDShouldReturnFalse() {
      final T id = with(UUID_V7);
      final OtherId otherId = new OtherId(UUID_V7);
      assertFalse(id.equals(otherId), "Should return false for another id type");
      assertFalse(otherId.equals(id), "equals should be symmetric");
    }

    @Test
    void givenSameClassWithDifferentUUIDShouldReturnFalse() {
      final T id1 = with(UUID_V7);
      final T id2 = with(UUID_V7_ALTERNATIVE);
      assertFalse(id1.equals(id2), "Should return false for different UUIDs");
      assertFalse(id2.equals(id1), "equals should be symmetric");
    }

    @Test
    void givenSameClassWithSameUUIDShouldReturnTrue() {
      final T id1 = with(UUID_V7);
      final T id2 = with(UUID.fromString(UUID_V7.toString()));
      assertTrue(id1.equals(id2), "Should return true for same UUIDs");
      assertTrue(id2.equals(id1), "equals should be symmetric");
    }
  }

  @Nested
  class HashCode {
    @Test
    void givenTwoIdsWithSameUUIDShouldReturnSameHashCode() {
      final T id1 = with(UUID_V7);
      final T id2 = with(UUID.fromString(UUID_V7.toString()));
      assertEquals(id1.hashCode(), id2.hashCode(), "Should return same hash code for same UUIDs");
    }

    @Test
    void givenSelectedDifferentUUIDsShouldReturnDifferentHashCodes() {
      final T id1 = with(UUID_V7);
      final T id2 = with(UUID_V7_ALTERNATIVE);
      assertNotEquals(
          id1.hashCode(), id2.hashCode(), "Should return different hash codes for selected UUIDs");
    }
  }

  @Nested
  class ToString {
    @Test
    void shouldReturnProperStringRepresentation() {
      final T id = with(UUID_V7);
      assertEquals(typeName() + "{value=" + UUID_V7 + '}', id.toString());
    }
  }

  private static final class OtherId extends Id {
    OtherId(final UUID value) {
      super(value);
    }
  }
}
