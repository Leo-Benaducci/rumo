package br.com.lbenaducci.rumo.features.entry.domain.models.entities;

import static org.junit.jupiter.api.Assertions.*;

import br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects.Content;
import br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects.EntryBatchId;
import br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects.EntryId;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class EntryBatchTest {
  static final EntryBatchId ID =
      EntryBatchId.with(UUID.fromString("01a26526-9796-71a0-ad4b-b87a2bb13f12"));
  static final EntryBatchId ID_ALTERNATIVE =
      EntryBatchId.with(UUID.fromString("01a26532-e643-77fc-bcb2-b038c7804e68"));
  static final Instant RECORDED_AT = Instant.parse("2026-12-12T17:30:00.123456Z");
  static final Instant RECORDED_AT_ALTERNATIVE = Instant.parse("2026-12-13T09:00:00Z");
  static final Instant RECORDED_AT_WITH_NANOS = Instant.parse("2026-12-12T17:30:00.123456789Z");
  static final Clock CLOCK = Clock.fixed(RECORDED_AT, ZoneOffset.UTC);
  static final Entry ENTRY =
      Entry.with(
          EntryId.with(UUID.fromString("01a26540-0000-7000-8000-000000000001")),
          Content.with("Planning meeting with the team"),
          RECORDED_AT);
  static final Entry ENTRY_ALTERNATIVE =
      Entry.with(
          EntryId.with(UUID.fromString("01a26540-0000-7000-8000-000000000002")),
          Content.with("Quarterly budget review"),
          RECORDED_AT);
  static final List<Entry> ENTRIES = List.of(ENTRY, ENTRY_ALTERNATIVE);

  @Nested
  class Create {
    @Test
    void givenEntriesShouldInstanceWithEntries() {
      final EntryBatch batch = EntryBatch.create(ENTRIES, CLOCK);
      assertEquals(ENTRIES, batch.entries(), "Entries should match");
    }

    @Test
    void givenClockShouldRecordCurrentInstant() {
      final EntryBatch batch = EntryBatch.create(ENTRIES, CLOCK);
      assertEquals(RECORDED_AT, batch.recordedAt(), "RecordedAt should be the clock instant");
    }

    @Test
    void givenClockWithNanosecondsShouldTruncateRecordedAtToMicroseconds() {
      final Clock clock = Clock.fixed(RECORDED_AT_WITH_NANOS, ZoneOffset.UTC);
      final EntryBatch batch = EntryBatch.create(ENTRIES, clock);
      assertEquals(RECORDED_AT, batch.recordedAt(), "RecordedAt should be truncated to micros");
    }

    @Test
    void shouldGenerateId() {
      final EntryBatch batch = EntryBatch.create(ENTRIES, CLOCK);
      assertNotNull(batch.id(), "Id should be generated");
    }

    @Test
    void whenCreateTwoTimesShouldGenerateDifferentIds() {
      final EntryBatch batch1 = EntryBatch.create(ENTRIES, CLOCK);
      final EntryBatch batch2 = EntryBatch.create(ENTRIES, CLOCK);
      assertNotEquals(batch1.id(), batch2.id(), "Ids should be different");
    }

    @Test
    void givenNullEntriesShouldThrowException() {
      final String expectedMessage = "Entries must not be null";
      final NullPointerException exception =
          assertThrows(
              NullPointerException.class, () -> EntryBatch.create(null, CLOCK), expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void givenNullClockShouldThrowException() {
      final String expectedMessage = "Clock must not be null";
      final NullPointerException exception =
          assertThrows(
              NullPointerException.class, () -> EntryBatch.create(ENTRIES, null), expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }
  }

  @Nested
  class With {
    @Test
    void givenValidValuesShouldInstanceWithValues() {
      final EntryBatch batch = EntryBatch.with(ID, ENTRIES, RECORDED_AT);
      assertEquals(ID, batch.id(), "Id should match");
      assertEquals(ENTRIES, batch.entries(), "Entries should match");
      assertEquals(RECORDED_AT, batch.recordedAt(), "RecordedAt should match");
    }

    @Test
    void givenRecordedAtWithNanosecondsShouldTruncateToMicroseconds() {
      final EntryBatch batch = EntryBatch.with(ID, ENTRIES, RECORDED_AT_WITH_NANOS);
      assertEquals(RECORDED_AT, batch.recordedAt(), "RecordedAt should be truncated to micros");
    }

    @Test
    void givenNullIdShouldThrowException() {
      final String expectedMessage = "Id must not be null";
      final NullPointerException exception =
          assertThrows(
              NullPointerException.class,
              () -> EntryBatch.with(null, ENTRIES, RECORDED_AT),
              expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void givenNullEntriesShouldThrowException() {
      final String expectedMessage = "Entries must not be null";
      final NullPointerException exception =
          assertThrows(
              NullPointerException.class,
              () -> EntryBatch.with(ID, null, RECORDED_AT),
              expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void givenNullRecordedAtShouldThrowException() {
      final String expectedMessage = "RecordedAt must not be null";
      final NullPointerException exception =
          assertThrows(
              NullPointerException.class,
              () -> EntryBatch.with(ID, ENTRIES, null),
              expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }
  }

  @Nested
  class Entries {
    @Test
    void givenSingleEntryShouldInstance() {
      final EntryBatch batch = EntryBatch.with(ID, List.of(ENTRY), RECORDED_AT);
      assertEquals(List.of(ENTRY), batch.entries(), "Single entry should be accepted");
    }

    @Test
    void givenEntriesShouldKeepTheirOrder() {
      final List<Entry> reversed = List.of(ENTRY_ALTERNATIVE, ENTRY);
      final EntryBatch batch = EntryBatch.with(ID, reversed, RECORDED_AT);
      assertEquals(reversed, batch.entries(), "Entries order should be preserved");
    }

    @Test
    void givenEmptyEntriesShouldThrowException() {
      final String expectedMessage = "Entries must not be empty";
      final List<Entry> entries = List.of();
      final IllegalArgumentException exception =
          assertThrows(
              IllegalArgumentException.class,
              () -> EntryBatch.with(ID, entries, RECORDED_AT),
              expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void givenEntriesWithNullShouldThrowException() {
      final String expectedMessage = "Entries must not contain null";
      final List<Entry> entries = Arrays.asList(ENTRY, null);
      final NullPointerException exception =
          assertThrows(
              NullPointerException.class,
              () -> EntryBatch.with(ID, entries, RECORDED_AT),
              expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void givenEntriesWithSameIdShouldThrowException() {
      final String expectedMessage = "Entries must not contain duplicates";
      final List<Entry> entries = List.of(ENTRY, ENTRY);
      final IllegalArgumentException exception =
          assertThrows(
              IllegalArgumentException.class,
              () -> EntryBatch.with(ID, entries, RECORDED_AT),
              expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void givenMutableListShouldNotReflectLaterChanges() {
      final List<Entry> entries = new ArrayList<>(List.of(ENTRY));
      final EntryBatch batch = EntryBatch.with(ID, entries, RECORDED_AT);
      entries.add(ENTRY_ALTERNATIVE);
      assertEquals(List.of(ENTRY), batch.entries(), "Batch should keep its own copy of entries");
    }

    @Test
    void entriesShouldBeUnmodifiable() {
      final EntryBatch batch = EntryBatch.with(ID, ENTRIES, RECORDED_AT);
      final List<Entry> entries = batch.entries();
      assertThrows(
          UnsupportedOperationException.class,
          () -> entries.add(ENTRY),
          "Entries should not be modifiable");
    }
  }

  @Nested
  @SuppressWarnings("SimplifiableAssertion")
  class Equals {
    @Test
    @SuppressWarnings("EqualsWithItself")
    void givenSameObjectShouldReturnTrue() {
      final EntryBatch batch = EntryBatch.with(ID, ENTRIES, RECORDED_AT);
      assertTrue(batch.equals(batch), "Should return true for same object");
    }

    @Test
    @SuppressWarnings("ConstantValue")
    void givenNullShouldReturnFalse() {
      final EntryBatch batch = EntryBatch.with(ID, ENTRIES, RECORDED_AT);
      assertFalse(batch.equals(null), "Should return false for null");
    }

    @Test
    void givenDifferentTypeShouldReturnFalse() {
      final EntryBatch batch = EntryBatch.with(ID, ENTRIES, RECORDED_AT);
      assertFalse(batch.equals(new Object()), "Should return false for different type");
    }

    @Test
    void givenSameIdWithDifferentValuesShouldReturnTrue() {
      final EntryBatch batch1 = EntryBatch.with(ID, ENTRIES, RECORDED_AT);
      final EntryBatch batch2 = EntryBatch.with(ID, List.of(ENTRY), RECORDED_AT_ALTERNATIVE);
      assertTrue(batch1.equals(batch2), "Should return true for same id");
      assertTrue(batch2.equals(batch1), "equals should be symmetric");
    }

    @Test
    void givenDifferentIdWithSameValuesShouldReturnFalse() {
      final EntryBatch batch1 = EntryBatch.with(ID, ENTRIES, RECORDED_AT);
      final EntryBatch batch2 = EntryBatch.with(ID_ALTERNATIVE, ENTRIES, RECORDED_AT);
      assertFalse(batch1.equals(batch2), "Should return false for different ids");
      assertFalse(batch2.equals(batch1), "equals should be symmetric");
    }
  }

  @Nested
  class HashCode {
    @Test
    void givenSameIdWithDifferentValuesShouldReturnSameHashCode() {
      final EntryBatch batch1 = EntryBatch.with(ID, ENTRIES, RECORDED_AT);
      final EntryBatch batch2 = EntryBatch.with(ID, List.of(ENTRY), RECORDED_AT_ALTERNATIVE);
      assertEquals(
          batch1.hashCode(), batch2.hashCode(), "Should return same hash code for same id");
    }

    @Test
    void givenSelectedDifferentIdsShouldReturnDifferentHashCodes() {
      final EntryBatch batch1 = EntryBatch.with(ID, ENTRIES, RECORDED_AT);
      final EntryBatch batch2 = EntryBatch.with(ID_ALTERNATIVE, ENTRIES, RECORDED_AT);
      assertNotEquals(
          batch1.hashCode(),
          batch2.hashCode(),
          "Should return different hash codes for selected ids");
    }
  }

  @Nested
  class ToString {
    @Test
    void shouldReturnIdEntryCountAndRecordedAt() {
      final EntryBatch batch = EntryBatch.with(ID, ENTRIES, RECORDED_AT);
      assertEquals(
          "EntryBatch{id=" + ID + ", entries=2, recordedAt=" + RECORDED_AT + '}', batch.toString());
    }
  }
}
