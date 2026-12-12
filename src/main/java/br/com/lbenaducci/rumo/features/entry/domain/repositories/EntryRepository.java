package br.com.lbenaducci.rumo.features.entry.domain.repositories;

import br.com.lbenaducci.rumo.features.entry.domain.models.entities.EntryBatch;

@SuppressWarnings("PMD.ImplicitFunctionalInterface")
public interface EntryRepository {

  void save(EntryBatch batch);
}
