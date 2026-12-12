package br.com.lbenaducci.rumo.features.entry.domain.models.entities;

import static org.junit.jupiter.api.Assertions.*;

import br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects.Content;
import br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects.EntryId;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class EntryTest {
  static final EntryId ID = EntryId.with(UUID.fromString("01a26526-9796-71a0-ad4b-b87a2bb13f12"));
  static final EntryId ID_ALTERNATIVE =
      EntryId.with(UUID.fromString("01a26532-e643-77fc-bcb2-b038c7804e68"));
  static final Content CONTENT = Content.with("Planning meeting with the team");
  static final Content CONTENT_ALTERNATIVE = Content.with("Quarterly budget review");
  static final Instant RECORDED_AT = Instant.parse("2026-12-12T17:30:00.123456Z");
  static final Instant RECORDED_AT_ALTERNATIVE = Instant.parse("2026-12-13T09:00:00Z");
  static final Instant RECORDED_AT_WITH_NANOS = Instant.parse("2026-12-12T17:30:00.123456789Z");
  static final Clock CLOCK = Clock.fixed(RECORDED_AT, ZoneOffset.UTC);

  @Nested
  class Create {
    @Test
    void givenContentShouldInstanceWithContent() {
      final Entry entry = Entry.create(CONTENT, CLOCK);
      assertEquals(CONTENT, entry.content(), "Content should match");
    }

    @Test
    void givenClockShouldRecordCurrentInstant() {
      final Entry entry = Entry.create(CONTENT, CLOCK);
      assertEquals(RECORDED_AT, entry.recordedAt(), "RecordedAt should be the clock instant");
    }

    @Test
    void givenClockWithNanosecondsShouldTruncateRecordedAtToMicroseconds() {
      final Clock clock = Clock.fixed(RECORDED_AT_WITH_NANOS, ZoneOffset.UTC);
      final Entry entry = Entry.create(CONTENT, clock);
      assertEquals(RECORDED_AT, entry.recordedAt(), "RecordedAt should be truncated to micros");
    }

    @Test
    void shouldGenerateId() {
      final Entry entry = Entry.create(CONTENT, CLOCK);
      assertNotNull(entry.id(), "Id should be generated");
    }

    @Test
    void whenCreateTwoTimesShouldGenerateDifferentIds() {
      final Entry entry1 = Entry.create(CONTENT, CLOCK);
      final Entry entry2 = Entry.create(CONTENT, CLOCK);
      assertNotEquals(entry1.id(), entry2.id(), "Ids should be different");
    }

    @Test
    void givenNullContentShouldThrowException() {
      final String expectedMessage = "Content must not be null";
      final NullPointerException exception =
          assertThrows(
              NullPointerException.class, () -> Entry.create(null, CLOCK), expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void givenNullClockShouldThrowException() {
      final String expectedMessage = "Clock must not be null";
      final NullPointerException exception =
          assertThrows(
              NullPointerException.class, () -> Entry.create(CONTENT, null), expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }
  }

  @Nested
  class With {
    @Test
    void givenValidValuesShouldInstanceWithValues() {
      final Entry entry = Entry.with(ID, CONTENT, RECORDED_AT);
      assertEquals(ID, entry.id(), "Id should match");
      assertEquals(CONTENT, entry.content(), "Content should match");
      assertEquals(RECORDED_AT, entry.recordedAt(), "RecordedAt should match");
    }

    @Test
    void givenRecordedAtWithNanosecondsShouldTruncateToMicroseconds() {
      final Entry entry = Entry.with(ID, CONTENT, RECORDED_AT_WITH_NANOS);
      assertEquals(RECORDED_AT, entry.recordedAt(), "RecordedAt should be truncated to micros");
    }

    @Test
    void givenNullIdShouldThrowException() {
      final String expectedMessage = "Id must not be null";
      final NullPointerException exception =
          assertThrows(
              NullPointerException.class,
              () -> Entry.with(null, CONTENT, RECORDED_AT),
              expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void givenNullContentShouldThrowException() {
      final String expectedMessage = "Content must not be null";
      final NullPointerException exception =
          assertThrows(
              NullPointerException.class, () -> Entry.with(ID, null, RECORDED_AT), expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void givenNullRecordedAtShouldThrowException() {
      final String expectedMessage = "RecordedAt must not be null";
      final NullPointerException exception =
          assertThrows(
              NullPointerException.class, () -> Entry.with(ID, CONTENT, null), expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }
  }

  @Nested
  @SuppressWarnings("SimplifiableAssertion")
  class Equals {
    @Test
    @SuppressWarnings("EqualsWithItself")
    void givenSameObjectShouldReturnTrue() {
      final Entry entry = Entry.with(ID, CONTENT, RECORDED_AT);
      assertTrue(entry.equals(entry), "Should return true for same object");
    }

    @Test
    @SuppressWarnings("ConstantValue")
    void givenNullShouldReturnFalse() {
      final Entry entry = Entry.with(ID, CONTENT, RECORDED_AT);
      assertFalse(entry.equals(null), "Should return false for null");
    }

    @Test
    void givenDifferentTypeShouldReturnFalse() {
      final Entry entry = Entry.with(ID, CONTENT, RECORDED_AT);
      assertFalse(entry.equals(new Object()), "Should return false for different type");
    }

    @Test
    void givenSameIdWithDifferentValuesShouldReturnTrue() {
      final Entry entry1 = Entry.with(ID, CONTENT, RECORDED_AT);
      final Entry entry2 = Entry.with(ID, CONTENT_ALTERNATIVE, RECORDED_AT_ALTERNATIVE);
      assertTrue(entry1.equals(entry2), "Should return true for same id");
      assertTrue(entry2.equals(entry1), "equals should be symmetric");
    }

    @Test
    void givenDifferentIdWithSameValuesShouldReturnFalse() {
      final Entry entry1 = Entry.with(ID, CONTENT, RECORDED_AT);
      final Entry entry2 = Entry.with(ID_ALTERNATIVE, CONTENT, RECORDED_AT);
      assertFalse(entry1.equals(entry2), "Should return false for different ids");
      assertFalse(entry2.equals(entry1), "equals should be symmetric");
    }
  }

  @Nested
  class HashCode {
    @Test
    void givenSameIdWithDifferentValuesShouldReturnSameHashCode() {
      final Entry entry1 = Entry.with(ID, CONTENT, RECORDED_AT);
      final Entry entry2 = Entry.with(ID, CONTENT_ALTERNATIVE, RECORDED_AT_ALTERNATIVE);
      assertEquals(
          entry1.hashCode(), entry2.hashCode(), "Should return same hash code for same id");
    }

    @Test
    void givenSelectedDifferentIdsShouldReturnDifferentHashCodes() {
      final Entry entry1 = Entry.with(ID, CONTENT, RECORDED_AT);
      final Entry entry2 = Entry.with(ID_ALTERNATIVE, CONTENT, RECORDED_AT);
      assertNotEquals(
          entry1.hashCode(),
          entry2.hashCode(),
          "Should return different hash codes for selected ids");
    }
  }

  @Nested
  class ToString {
    @Test
    void shouldReturnIdAndRecordedAtWithoutContent() {
      final Entry entry = Entry.with(ID, CONTENT, RECORDED_AT);
      assertEquals("Entry{id=" + ID + ", recordedAt=" + RECORDED_AT + '}', entry.toString());
    }
  }
}
