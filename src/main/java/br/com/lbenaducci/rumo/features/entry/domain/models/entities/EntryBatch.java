package br.com.lbenaducci.rumo.features.entry.domain.models.entities;

import br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects.EntryBatchId;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

public final class EntryBatch {
  private static final ChronoUnit RECORDED_AT_PRECISION = ChronoUnit.MICROS;
  private final EntryBatchId id;
  private final List<Entry> entries;
  private final Instant recordedAt;

  private EntryBatch(final EntryBatchId id, final List<Entry> entries, final Instant recordedAt) {
    this.id = id;
    this.entries = List.copyOf(entries);
    this.recordedAt = recordedAt;
  }

  public static EntryBatch create(final List<Entry> entries, final Clock clock) {
    Objects.requireNonNull(entries, "Entries must not be null");
    Objects.requireNonNull(clock, "Clock must not be null");
    return with(EntryBatchId.generate(), entries, clock.instant());
  }

  public static EntryBatch with(
      final EntryBatchId id, final List<Entry> entries, final Instant recordedAt) {
    Objects.requireNonNull(id, "Id must not be null");
    Objects.requireNonNull(entries, "Entries must not be null");
    Objects.requireNonNull(recordedAt, "RecordedAt must not be null");
    validate(entries);
    return new EntryBatch(id, entries, recordedAt.truncatedTo(RECORDED_AT_PRECISION));
  }

  private static void validate(final List<Entry> entries) {
    if (entries.isEmpty()) {
      throw new IllegalArgumentException("Entries must not be empty");
    }
    entries.forEach(entry -> Objects.requireNonNull(entry, "Entries must not contain null"));
    if (entries.stream().distinct().count() != entries.size()) {
      throw new IllegalArgumentException("Entries must not contain duplicates");
    }
  }

  public EntryBatchId id() {
    return id;
  }

  public List<Entry> entries() {
    return entries;
  }

  public Instant recordedAt() {
    return recordedAt;
  }

  @Override
  public boolean equals(final Object obj) {
    return obj instanceof EntryBatch entryBatch && id.equals(entryBatch.id);
  }

  @Override
  public int hashCode() {
    return id.hashCode();
  }

  @Override
  public String toString() {
    return "EntryBatch{id="
        + id
        + ", entries="
        + entries.size()
        + ", recordedAt="
        + recordedAt
        + '}';
  }
}
