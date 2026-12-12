package br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class EntryBatchIdTest {
  static final UUID UUID_V7_ALTERNATIVE = UUID.fromString("01a26532-e643-77fc-bcb2-b038c7804e68");
  static final UUID UUID_V7 = UUID.fromString("01a26526-9796-71a0-ad4b-b87a2bb13f12");

  @Nested
  class Generate {
    @Test
    void shouldGenerateUUIDv7WithRfcVariant() {
      final int expectedVersion = 7;
      final int expectedVariant = 2;
      final EntryBatchId id = EntryBatchId.generate();
      assertEquals(expectedVersion, id.value().version(), "UUID version should be 7");
      assertEquals(expectedVariant, id.value().variant(), "UUID variant should be 2");
    }

    @Test
    void whenGenerateTwoTimesShouldReturnDifferentValues() {
      final EntryBatchId id1 = EntryBatchId.generate();
      final EntryBatchId id2 = EntryBatchId.generate();
      assertNotEquals(id1.value(), id2.value(), "UUIDs should be different");
    }
  }

  @Nested
  class With {
    @Test
    void givenUUIDv7WithRfcVariantShouldInstanceWithUUID() {
      final EntryBatchId id = EntryBatchId.with(UUID_V7);
      assertEquals(UUID_V7, id.value(), "UUID should match");
    }

    @Test
    void givenUUIDv7WithNonRfcVariantShouldThrowException() {
      final String expectedMessage = "UUID must be variant 2";
      final UUID uuid = UUID.fromString("56c1d140-d74a-7929-21d1-40d74ad929c6");
      assertEquals(7, uuid.version());
      assertEquals(0, uuid.variant());
      final IllegalArgumentException exception =
          assertThrows(
              IllegalArgumentException.class, () -> EntryBatchId.with(uuid), expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void givenUUIDv4ShouldThrowException() {
      final String expectedMessage = "UUID must be version 7";
      final UUID uuid = UUID.fromString("56c1d140-d74a-4929-81d1-40d74ad929c6");
      final IllegalArgumentException exception =
          assertThrows(
              IllegalArgumentException.class, () -> EntryBatchId.with(uuid), expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void givenNullShouldThrowException() {
      final String expectedMessage = "UUID must not be null";
      final NullPointerException exception =
          assertThrows(
              NullPointerException.class, () -> EntryBatchId.with(null), "UUID should not be null");
      assertEquals(expectedMessage, exception.getMessage());
    }
  }

  @Nested
  @SuppressWarnings("SimplifiableAssertion")
  class Equals {
    @Test
    @SuppressWarnings("EqualsWithItself")
    void givenSameObjectShouldReturnTrue() {
      final EntryBatchId id = EntryBatchId.with(UUID_V7);
      assertTrue(id.equals(id), "Should return true for same object");
    }

    @Test
    @SuppressWarnings("ConstantValue")
    void givenNullShouldReturnFalse() {
      final EntryBatchId id = EntryBatchId.with(UUID_V7);
      assertFalse(id.equals(null), "Should return false for null");
    }

    @Test
    void givenDifferentTypeShouldReturnFalse() {
      final EntryBatchId id = EntryBatchId.with(UUID_V7);
      assertFalse(id.equals(new Object()), "Should return false for different type");
    }

    @Test
    void givenSameClassWithDifferentUUIDShouldReturnFalse() {
      final EntryBatchId id1 = EntryBatchId.with(UUID_V7);
      final EntryBatchId id2 = EntryBatchId.with(UUID_V7_ALTERNATIVE);
      assertFalse(id1.equals(id2), "Should return false for different UUIDs");
      assertFalse(id2.equals(id1), "equals should be symmetric");
    }

    @Test
    void givenSameClassWithSameUUIDShouldReturnTrue() {
      final EntryBatchId id1 = EntryBatchId.with(UUID_V7);
      final EntryBatchId id2 = EntryBatchId.with(UUID.fromString(UUID_V7.toString()));
      assertTrue(id1.equals(id2), "Should return true for same UUIDs");
      assertTrue(id2.equals(id1), "equals should be symmetric");
    }
  }

  @Nested
  class HashCode {
    @Test
    void givenTwoEntryBatchIdWithSameUUIDShouldReturnSameHashCode() {
      final EntryBatchId id1 = EntryBatchId.with(UUID_V7);
      final EntryBatchId id2 = EntryBatchId.with(UUID.fromString(UUID_V7.toString()));
      assertEquals(id1.hashCode(), id2.hashCode(), "Should return same hash code for same UUIDs");
    }

    @Test
    void givenSelectedDifferentUUIDsShouldReturnDifferentHashCodes() {
      final EntryBatchId id1 = EntryBatchId.with(UUID_V7);
      final EntryBatchId id2 = EntryBatchId.with(UUID_V7_ALTERNATIVE);
      assertNotEquals(
          id1.hashCode(), id2.hashCode(), "Should return different hash codes for selected UUIDs");
    }
  }

  @Nested
  class ToString {
    @Test
    void shouldReturnProperStringRepresentation() {
      final EntryBatchId id = EntryBatchId.with(UUID_V7);
      assertEquals("EntryBatchId{value=" + UUID_V7 + '}', id.toString());
    }
  }
}
