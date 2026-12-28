package com.cinebook.controller;

import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

/** Serve the exported Next client and Spring API on a single HTTPS origin. */
@RestController
@Profile("prod & free")
public class FreeHostController {
  @GetMapping("/healthz")
  public Map<String, String> health() {
    return Map.of("status", "up");
  }

  @GetMapping(
      value = "/{page:movies|cinemas|tickets|account|saved|admin|owner}",
      produces = MediaType.TEXT_HTML_VALUE)
  public ClassPathResource page(@PathVariable String page) {
    return new ClassPathResource("static/" + page + ".html");
  }

  @GetMapping(
      value = "/{section:movies|cinemas|tickets|seats}/open",
      produces = MediaType.TEXT_HTML_VALUE)
  public ClassPathResource details(@PathVariable String section) {
    return new ClassPathResource("static/" + section + "/open.html");
  }

  @GetMapping("/{section:movies|cinemas|tickets|seats}/{id:[0-9a-fA-F-]+}")
  public RedirectView oldLink(@PathVariable String section, @PathVariable String id) {
    return new RedirectView("/" + section + "/open?id=" + id);
  }
}
