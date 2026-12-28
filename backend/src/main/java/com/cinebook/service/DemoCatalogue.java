package com.cinebook.service;

import com.cinebook.repository.DemoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DemoCatalogue {
  private final DemoRepository repository;

  public DemoCatalogue(DemoRepository repository) {
    this.repository = repository;
  }

  /** Keep the film switch and its first week of shows atomic across restarts. */
  @Transactional
  public void refresh() {
    if (!Boolean.TRUE.equals(repository.canInstall())) return;

    boolean install = repository.claimEdition() > 0;
    if (install || Boolean.TRUE.equals(repository.needsShows())) {
      repository.populate(install);
    }
  }
}
