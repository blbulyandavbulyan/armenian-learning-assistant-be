package com.blbulyandavbulyan.larm.config;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "app.security")
public record AppSecurityProperties(
        CorsProperties cors,

        @DefaultValue("true")
        boolean enabled,

        // Whether Swagger UI and OpenAPI docs endpoints are accessible without authentication
        @DefaultValue("false")
        boolean publicApiDocs) {
    public record CorsProperties(List<String> allowedOriginPatterns) {
    }

    public List<String> allowedOriginPatterns() {
        return Optional.ofNullable(cors())
                .map(CorsProperties::allowedOriginPatterns)
                .orElse(Collections.emptyList());
    }
}
