package fr.damienjourdan.blobby_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import fr.damienjourdan.blobby_api.configuration.CustomProperties;

@SpringBootApplication

@EnableConfigurationProperties(CustomProperties.class)
public class BlobbyApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(BlobbyApiApplication.class, args);
	}

}
