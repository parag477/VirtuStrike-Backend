package com.virtustrike.gaming.pvt.software.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfigration {

	@Bean
	public OpenAPI defineOpenApi() {
		Contact myContact = new Contact().name("VirtuStrike");

		Info information = new Info().title("VirtuStrike-Management").version("1.0").description(
				"This documentation provides API details for managing customer profiles, roles, and access control in the VirtuStrike VR Gaming Platform.")
				.contact(myContact);

		return new OpenAPI().info(information);
	}
}