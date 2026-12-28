package com.cinebook.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!prod")
class OpenApiConfig {

  @Bean
  OpenAPI documentation() {
    return new OpenAPI()
        .info(
            new Info()
                .title("CineBook API")
                .version("8.0.0")
                .description(
                    "Sign in via POST /api/public/login and paste the returned access token into"
                        + " Authorize. Use a local test database. To register, request a REGISTER"
                        + " code and submit it with name, email and password. The refresh endpoint"
                        + " needs the same browser cookie and the session ID returned at sign-in."))
        .components(
            new Components()
                .addSecuritySchemes(
                    "accessToken",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
  }

  @Bean
  OpenApiCustomizer markProtectedRoutes() {
    return spec ->
        spec.getPaths()
            .forEach(
                (path, item) -> {
                  if (!path.startsWith("/api/public/"))
                    item.readOperations()
                        .forEach(
                            op ->
                                op.addSecurityItem(
                                    new SecurityRequirement().addList("accessToken")));
                });
  }
}
