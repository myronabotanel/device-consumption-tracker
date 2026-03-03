package com.example.demo.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

	@Bean
	public OpenAPI monitoringOpenAPI() {
		return new OpenAPI()
				.components(new Components())
				.info(new Info()
						.title("Monitoring Service API")
						.description("APIs to query device hourly consumption and monitoring data")
						.version("0.0.1"));
	}

}
