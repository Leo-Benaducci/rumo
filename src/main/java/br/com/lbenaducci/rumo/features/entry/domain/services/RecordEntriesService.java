package br.com.lbenaducci.rumo.features.entry.domain.services;

import br.com.lbenaducci.rumo.features.entry.domain.models.entities.Entry;
import br.com.lbenaducci.rumo.features.entry.domain.models.entities.EntryBatch;
import br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects.Content;
import br.com.lbenaducci.rumo.features.entry.domain.repositories.EntryRepository;
import java.time.Clock;
import java.util.List;
import java.util.Objects;

public final class RecordEntriesService {
  private final EntryRepository repository;
  private final Clock clock;

  public RecordEntriesService(final EntryRepository repository, final Clock clock) {
    this.repository = Objects.requireNonNull(repository, "Repository must not be null");
    this.clock = Objects.requireNonNull(clock, "Clock must not be null");
  }

  public EntryBatch record(final List<Content> contents) {
    Objects.requireNonNull(contents, "Contents must not be null");
    final Clock now = Clock.fixed(clock.instant(), clock.getZone());
    final List<Entry> entries =
        contents.stream().map(content -> Entry.create(content, now)).toList();
    final EntryBatch batch = EntryBatch.create(entries, now);
    repository.save(batch);
    return batch;
  }
}
