package br.com.lbenaducci.rumo.features.entry.domain.services;

import static org.junit.jupiter.api.Assertions.*;

import br.com.lbenaducci.rumo.features.entry.domain.models.entities.Entry;
import br.com.lbenaducci.rumo.features.entry.domain.models.entities.EntryBatch;
import br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects.Content;
import br.com.lbenaducci.rumo.features.entry.domain.repositories.EntryRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class RecordEntriesServiceTest {
  static final Instant NOW = Instant.parse("2026-12-12T17:30:00.123456Z");
  static final Content CONTENT = Content.with("Planning meeting with the team");
  static final Content CONTENT_ALTERNATIVE = Content.with("Quarterly budget review");
  static final List<Content> CONTENTS = List.of(CONTENT, CONTENT_ALTERNATIVE);

  FakeEntryRepository repository;
  RecordEntriesService service;

  @BeforeEach
  void setUp() {
    repository = new FakeEntryRepository();
    service = new RecordEntriesService(repository, Clock.fixed(NOW, ZoneOffset.UTC));
  }

  @Nested
  class Constructor {
    @Test
    void givenNullRepositoryShouldThrowException() {
      final String expectedMessage = "Repository must not be null";
      final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
      final NullPointerException exception =
          assertThrows(
              NullPointerException.class,
              () -> new RecordEntriesService(null, clock),
              expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void givenNullClockShouldThrowException() {
      final String expectedMessage = "Clock must not be null";
      final NullPointerException exception =
          assertThrows(
              NullPointerException.class,
              () -> new RecordEntriesService(repository, null),
              expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
    }
  }

  @Nested
  class RecordEntries {
    @Test
    void givenContentsShouldSaveOneBatch() {
      service.record(CONTENTS);
      assertEquals(1, repository.saved.size(), "Should save exactly one batch");
    }

    @Test
    void givenContentsShouldCreateOneEntryPerContentInOrder() {
      service.record(CONTENTS);
      final List<Content> savedContents =
          repository.saved.getFirst().entries().stream().map(Entry::content).toList();
      assertEquals(CONTENTS, savedContents, "Should create one entry per content, in order");
    }

    @Test
    void givenRepeatedContentsShouldCreateDistinctEntries() {
      service.record(List.of(CONTENT, CONTENT));
      final List<Entry> entries = repository.saved.getFirst().entries();
      assertEquals(2, entries.size(), "Should create one entry for each repeated content");
      assertNotEquals(entries.get(0).id(), entries.get(1).id(), "Entries should have own ids");
    }

    @Test
    void givenContentsShouldReturnSavedBatch() {
      final EntryBatch batch = service.record(CONTENTS);
      assertSame(repository.saved.getFirst(), batch, "Should return the saved batch");
    }

    @Test
    void givenContentsShouldRecordBatchAndEntriesWithClockInstant() {
      final EntryBatch batch = service.record(CONTENTS);
      assertEquals(NOW, batch.recordedAt(), "Batch should be recorded at clock instant");
      batch
          .entries()
          .forEach(entry ->
              assertEquals(NOW, entry.recordedAt(), "Entry should be recorded at clock instant"));
    }

    @Test
    void givenTickingClockShouldRecordBatchAndEntriesAtSameInstant() {
      final RecordEntriesService tickingService =
          new RecordEntriesService(repository, new TickingClock(NOW));
      final EntryBatch batch = tickingService.record(CONTENTS);
      assertEquals(NOW, batch.recordedAt(), "Batch should be recorded at first clock reading");
      batch
          .entries()
          .forEach(entry ->
              assertEquals(
                  batch.recordedAt(),
                  entry.recordedAt(),
                  "Entries should share the batch instant"));
    }

    @Test
    void givenNullContentsShouldThrowExceptionAndNotSave() {
      final String expectedMessage = "Contents must not be null";
      final NullPointerException exception =
          assertThrows(NullPointerException.class, () -> service.record(null), expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
      assertTrue(repository.saved.isEmpty(), "Should not save anything");
    }

    @Test
    void givenEmptyContentsShouldThrowExceptionAndNotSave() {
      final String expectedMessage = "Entries must not be empty";
      final List<Content> contents = List.of();
      final IllegalArgumentException exception =
          assertThrows(
              IllegalArgumentException.class, () -> service.record(contents), expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
      assertTrue(repository.saved.isEmpty(), "Should not save anything");
    }

    @Test
    void givenContentsWithNullShouldThrowExceptionAndNotSave() {
      final String expectedMessage = "Content must not be null";
      final List<Content> contents = Arrays.asList(CONTENT, null);
      final NullPointerException exception =
          assertThrows(NullPointerException.class, () -> service.record(contents), expectedMessage);
      assertEquals(expectedMessage, exception.getMessage());
      assertTrue(repository.saved.isEmpty(), "Should not save anything");
    }
  }

  static final class FakeEntryRepository implements EntryRepository {
    final List<EntryBatch> saved = new ArrayList<>();

    @Override
    public void save(final EntryBatch batch) {
      saved.add(batch);
    }
  }

  static final class TickingClock extends Clock {
    private Instant current;

    TickingClock(final Instant start) {
      super();
      this.current = start;
    }

    @Override
    public ZoneId getZone() {
      return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(final ZoneId zone) {
      throw new UnsupportedOperationException();
    }

    @Override
    public Instant instant() {
      final Instant reading = current;
      current = current.plusSeconds(1);
      return reading;
    }
  }
}
