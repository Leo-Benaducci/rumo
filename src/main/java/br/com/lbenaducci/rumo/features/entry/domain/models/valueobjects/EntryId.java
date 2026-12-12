package br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects;

import br.com.lbenaducci.rumo.features.common.domain.models.valueobjects.Id;
import java.util.UUID;

public final class EntryId extends Id {
  private EntryId(final UUID value) {
    super(value);
  }

  public static EntryId generate() {
    return new EntryId(newValue());
  }

  public static EntryId with(final UUID value) {
    return new EntryId(value);
  }
}
