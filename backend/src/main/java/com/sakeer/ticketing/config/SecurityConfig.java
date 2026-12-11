package com.sakeer.ticketing.config;

import com.sakeer.ticketing.common.ApiError;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, JsonMapper jsonMapper) throws Exception {
		return http
			.authorizeHttpRequests(requests -> requests
				// Spring forwards failed requests to /error; without this they all turn into 401
				.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
				.requestMatchers(HttpMethod.GET, "/api/health").permitAll()
				.anyRequest().authenticated())
			// Security filters run before controllers, so @RestControllerAdvice can't format these
			.exceptionHandling(errors -> errors
				.authenticationEntryPoint((request, response, ex) ->
					writeError(jsonMapper, request, response, HttpStatus.UNAUTHORIZED, "Authentication required"))
				.accessDeniedHandler((request, response, ex) ->
					writeError(jsonMapper, request, response, HttpStatus.FORBIDDEN, "Access denied")))
			.build();
	}

	private void writeError(JsonMapper jsonMapper, HttpServletRequest request, HttpServletResponse response,
			HttpStatus status, String message) throws IOException {
		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		jsonMapper.writeValue(response.getOutputStream(), ApiError.of(status, message, request.getRequestURI()));
	}

}
