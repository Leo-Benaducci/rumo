package br.com.lbenaducci.rumo.features.entry.domain.models.valueobjects;

import br.com.lbenaducci.rumo.features.common.domain.models.valueobjects.IdTest;
import java.util.UUID;

class EntryBatchIdTest extends IdTest<EntryBatchId> {
  @Override
  protected EntryBatchId generate() {
    return EntryBatchId.generate();
  }

  @Override
  protected EntryBatchId with(final UUID value) {
    return EntryBatchId.with(value);
  }

  @Override
  protected String typeName() {
    return "EntryBatchId";
  }
}
