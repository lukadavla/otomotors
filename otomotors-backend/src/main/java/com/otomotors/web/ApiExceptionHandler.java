package com.otomotors.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorBody> badRequest(IllegalArgumentException ex) {
		return ResponseEntity.badRequest().body(ErrorBody.of("bad_request", ex.getMessage()));
	}

	/**
	 * Used by OpenAI embedding calls (missing key, HTTP errors from api.openai.com, parse failures).
	 */
	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<ErrorBody> illegalState(IllegalStateException ex) {
		log.warn("{}", ex.getMessage());
		boolean misconfigured = ex.getMessage() != null && ex.getMessage().contains("openai.api.key");
		HttpStatus status = misconfigured ? HttpStatus.SERVICE_UNAVAILABLE : HttpStatus.BAD_GATEWAY;
		String code = misconfigured ? "configuration_error" : "openai_error";
		return ResponseEntity.status(status).body(ErrorBody.of(code, ex.getMessage()));
	}

	@ExceptionHandler(DataAccessException.class)
	public ResponseEntity<ErrorBody> dataAccess(DataAccessException ex) {
		log.error("Database error", ex);
		if (hasCauseOfType(ex, UnsatisfiedLinkError.class)) {
			return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
					.body(ErrorBody.of("database_error",
							"JDBC could not load mssql-jdbc_auth (Windows integrated security). Run mvn process-resources, then start with -Djava.library.path=target/natives (see application.properties)."));
		}
		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
				.body(ErrorBody.of("database_error", "Could not read from the database. Check connectivity and that dbo.CarParts exists."));
	}

	private static boolean hasCauseOfType(Throwable ex, Class<? extends Throwable> type) {
		for (Throwable t = ex; t != null; t = t.getCause()) {
			if (type.isInstance(t)) {
				return true;
			}
		}
		return false;
	}

	@ExceptionHandler(HttpMessageNotWritableException.class)
	public ResponseEntity<ErrorBody> notWritable(HttpMessageNotWritableException ex) {
		log.error("Response serialization failed", ex);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(ErrorBody.of("serialization_error", ex.getMostSpecificCause().getMessage()));
	}

	public record ErrorBody(String error, String message) {
		static ErrorBody of(String code, String message) {
			return new ErrorBody(code, message != null ? message : "");
		}
	}
}
