package com.sakeer.ticketing.config;

import com.sakeer.ticketing.common.ApiError;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, JsonMapper jsonMapper) throws Exception {
		return http
			.authorizeHttpRequests(requests -> requests
				.requestMatchers(HttpMethod.GET, "/api/health").permitAll()
				.anyRequest().authenticated())
			.exceptionHandling(errors -> errors.authenticationEntryPoint(unauthorized(jsonMapper)))
			.build();
	}

	// Security filters run before controllers, so @RestControllerAdvice can't format this 401
	private AuthenticationEntryPoint unauthorized(JsonMapper jsonMapper) {
		return (request, response, ex) -> {
			HttpStatus status = HttpStatus.UNAUTHORIZED;
			response.setStatus(status.value());
			response.setContentType(MediaType.APPLICATION_JSON_VALUE);
			jsonMapper.writeValue(response.getOutputStream(),
					ApiError.of(status, "Authentication required", request.getRequestURI()));
		};
	}

}
