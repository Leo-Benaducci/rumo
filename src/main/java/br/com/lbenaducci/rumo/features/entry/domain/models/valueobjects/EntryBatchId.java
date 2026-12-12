package br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects;

import br.com.lbenaducci.rumo.features.common.domain.models.valueobjects.Id;
import java.util.UUID;

public final class EntryBatchId extends Id {
  private EntryBatchId(final UUID value) {
    super(value);
  }

  public static EntryBatchId generate() {
    return new EntryBatchId(newValue());
  }

  public static EntryBatchId with(final UUID value) {
    return new EntryBatchId(value);
  }
}
