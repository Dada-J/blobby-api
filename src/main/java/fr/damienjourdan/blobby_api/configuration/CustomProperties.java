package fr.damienjourdan.blobby_api.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

@Data 
@Configuration 
@ConfigurationProperties (prefix = "fr.damienjourdan.blobby-api")
public class CustomProperties {

    private String worldDir;
}
