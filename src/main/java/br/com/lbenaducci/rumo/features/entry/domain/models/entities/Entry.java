package br.com.lbenaducci.rumo.features.entry.domain.models.entities;

import br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects.Content;
import br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects.EntryId;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class Entry {
  private static final ChronoUnit RECORDED_AT_PRECISION = ChronoUnit.MICROS;
  private final EntryId id;
  private final Content content;
  private final Instant recordedAt;

  private Entry(final EntryId id, final Content content, final Instant recordedAt) {
    this.id = id;
    this.content = content;
    this.recordedAt = recordedAt;
  }

  public static Entry create(final Content content, final Clock clock) {
    Objects.requireNonNull(content, "Content must not be null");
    Objects.requireNonNull(clock, "Clock must not be null");
    return with(EntryId.generate(), content, clock.instant());
  }

  public static Entry with(final EntryId id, final Content content, final Instant recordedAt) {
    Objects.requireNonNull(id, "Id must not be null");
    Objects.requireNonNull(content, "Content must not be null");
    Objects.requireNonNull(recordedAt, "RecordedAt must not be null");
    return new Entry(id, content, recordedAt.truncatedTo(RECORDED_AT_PRECISION));
  }

  public EntryId id() {
    return id;
  }

  public Content content() {
    return content;
  }

  public Instant recordedAt() {
    return recordedAt;
  }

  @Override
  public boolean equals(final Object obj) {
    return obj instanceof Entry entry && id.equals(entry.id);
  }

  @Override
  public int hashCode() {
    return id.hashCode();
  }

  @Override
  public String toString() {
    return "Entry{id=" + id + ", recordedAt=" + recordedAt + '}';
  }
}
