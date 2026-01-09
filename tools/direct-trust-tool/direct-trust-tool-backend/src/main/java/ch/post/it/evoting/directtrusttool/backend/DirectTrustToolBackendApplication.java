/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;

import tools.jackson.databind.json.JsonMapper;

@SpringBootApplication
public class DirectTrustToolBackendApplication {

	static void main(final String[] args) {
		SpringApplication.run(DirectTrustToolBackendApplication.class, args);
	}

	@Bean
	public JsonMapper evotingMapper(){
		return DomainObjectMapper.getNewInstance();
	}

	@Bean
	public WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(final CorsRegistry registry) {
				registry.addMapping("/**").allowedMethods("*").allowedHeaders("*");
			}
		};
	}
}
