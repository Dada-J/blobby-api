package fr.damienjourdan.blobby_api.configuration;

import java.util.Arrays;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.core.io.Resource;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Validated
@ConfigurationProperties(prefix = "fr.damienjourdan.env")
public record CustomProperties(
    @Valid @NotNull ApiProperties blobbyApi,
    @Valid @NotNull JwtProperties jwt,
    @Valid @NotNull CorsProperties cors
) {
    public record ApiProperties(
        @NotBlank @DefaultValue("worlds") String worldDir
    ) {}

    public record JwtProperties(
        @NotNull @DefaultValue("classpath:keys/public.pem") Resource publicKeyLocation,
        @NotNull @DefaultValue("classpath:keys/private.pem") Resource privateKeyLocation
    ) {}

    public record CorsProperties(
        @NotBlank @DefaultValue("http://localhost:4200") String allowedOrigins
    ) {
        public String[] getOriginsFormated() {
            return Arrays.stream(this.allowedOrigins().split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toArray(String[]::new);
        }
    }
}