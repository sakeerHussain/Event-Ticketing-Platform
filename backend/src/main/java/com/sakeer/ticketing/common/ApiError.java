package com.sakeer.ticketing.common;

import org.springframework.http.HttpStatus;

/** The one JSON shape for every API error. */
public record ApiError(int status, String error, String message, String path) {

	public static ApiError of(HttpStatus status, String message, String path) {
		return new ApiError(status.value(), status.getReasonPhrase(), message, path);
	}

}
