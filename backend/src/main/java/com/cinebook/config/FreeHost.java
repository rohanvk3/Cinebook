package com.cinebook.config;

import com.cinebook.repository.DemoRepository;
import com.cinebook.service.DemoCatalogue;
import com.cinebook.service.SampleScreens;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@Profile("prod & free")
public class FreeHost {

  private final DemoRepository repository;
  private final boolean samples;
  private final DemoCatalogue catalogue;

  FreeHost(
      DemoRepository repository,
      DemoCatalogue catalogue,
      @Value("${cinebook.sample-catalogue:false}") boolean samples) {
    this.repository = repository;
    this.catalogue = catalogue;
    this.samples = samples;
  }

  @Bean
  ApplicationRunner preparePortfolio(SampleScreens screens) {
    return args -> {
      if (!new ClassPathResource("static/index.html").exists())
        throw new IllegalStateException(
            "Build the static frontend and use Maven profile free-host.");
      refreshCatalogue();
      if (samples && Boolean.TRUE.equals(repository.hasSampleDays())) screens.install();
    };
  }

  // A rolling window of shows keeps a sleeping portfolio usable. Never create demo identities.
  @Scheduled(cron = "0 5 0 * * *", zone = "Asia/Kolkata")
  public void refreshCatalogue() {
    if (samples) catalogue.refresh();
  }
}
