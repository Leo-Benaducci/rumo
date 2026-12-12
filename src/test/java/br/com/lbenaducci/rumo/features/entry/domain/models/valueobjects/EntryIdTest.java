package br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects;

import br.com.lbenaducci.rumo.features.common.domain.models.valueobjects.IdTest;
import java.util.UUID;

class EntryIdTest extends IdTest<EntryId> {
  @Override
  protected EntryId generate() {
    return EntryId.generate();
  }

  @Override
  protected EntryId with(final UUID value) {
    return EntryId.with(value);
  }

  @Override
  protected String typeName() {
    return "EntryId";
  }
}
