package com.cinebook.config;

import com.cinebook.repository.DemoRepository;
import com.cinebook.service.DemoCatalogue;
import com.cinebook.service.SampleScreens;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class ApplicationConfig {
  @Bean
  BCryptPasswordEncoder encoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  @Profile("!prod")
  ApplicationRunner demo(
      DemoRepository repository,
      BCryptPasswordEncoder encoder,
      SampleScreens screens,
      DemoCatalogue catalogue) {
    return args -> {
      repository.seedAudience();
      catalogue.refresh();
      screens.install();
      repository.seedOwner(encoder.encode("Cinema@123"));
      for (String role : new String[] {"ADMIN", "CUSTOMER"}) {
        repository.seedLocalUser(
            role.equals("ADMIN") ? "admin@cine.test" : "rohan@cine.test",
            role.equals("ADMIN") ? "Manager" : "Rohan",
            encoder.encode("Cinema@123"),
            role);
      }
    };
  }
}
