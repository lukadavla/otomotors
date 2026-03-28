package com.otomotors.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class OpenAiEmbeddingService {

	private static final String EMBEDDINGS_URL = "https://api.openai.com/v1/embeddings";
	private static final String MODEL = "text-embedding-3-large";

	private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30)).build();
	private final ObjectMapper objectMapper;
	private final String apiKey;

	public OpenAiEmbeddingService(ObjectMapper objectMapper, @Value("${openai.api.key:}") String apiKey) {
		this.objectMapper = objectMapper;
		this.apiKey = apiKey != null ? apiKey.trim() : "";
	}

	public double[] embedQuery(String input) {
		if (!StringUtils.hasText(apiKey)) {
			throw new IllegalStateException("openai.api.key is not configured");
		}
		String body;
		try {
			body = objectMapper.writeValueAsString(new EmbeddingsRequest(MODEL, input));
		}
		catch (Exception e) {
			throw new IllegalStateException("Failed to serialize embeddings request", e);
		}
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(EMBEDDINGS_URL))
				.timeout(Duration.ofMinutes(2))
				.header("Content-Type", "application/json")
				.header("Authorization", "Bearer " + apiKey)
				.POST(HttpRequest.BodyPublishers.ofString(body))
				.build();
		try {
			HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() < 200 || response.statusCode() >= 300) {
				throw new IllegalStateException(
						"OpenAI embeddings failed: HTTP " + response.statusCode() + " — " + response.body());
			}
			EmbeddingsResponse parsed = objectMapper.readValue(response.body(), EmbeddingsResponse.class);
			if (parsed.data() == null || parsed.data().isEmpty() || parsed.data().get(0).embedding() == null) {
				throw new IllegalStateException("OpenAI response missing embedding vector");
			}
			List<Double> vec = parsed.data().get(0).embedding();
			double[] out = new double[vec.size()];
			for (int i = 0; i < vec.size(); i++) {
				out[i] = vec.get(i);
			}
			return out;
		}
		catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("OpenAI embeddings request interrupted", e);
		}
		catch (IOException e) {
			throw new IllegalStateException("OpenAI embeddings request failed", e);
		}
	}

	private record EmbeddingsRequest(String model, String input) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	private record EmbeddingsResponse(List<EmbeddingData> data) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	private record EmbeddingData(List<Double> embedding) {
	}
}
