package com.example.microService;

import com.example.microService.config.keycloak.KeycloakProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(KeycloakProperties.class)
public class MicroServiceApplication {

	//hello1
	public static void main(String[] args) {
		SpringApplication.run(MicroServiceApplication.class, args);
	}

}
