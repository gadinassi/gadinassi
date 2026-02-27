package com.example.tase.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "tase.api")
public record TaseApiProperties(
        @NotBlank String baseUrl,
        @NotBlank String token,
        @NotBlank String indexPath,
        @NotBlank String derivativesPath,
        String indexCode,
        String contractNameField,
        String strikeField,
        String optionTypeField,
        String expirationField,
        String symbolField,
        String indexValueField
) {
}
