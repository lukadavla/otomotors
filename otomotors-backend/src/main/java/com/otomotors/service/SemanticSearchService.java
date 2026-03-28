package com.otomotors.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.otomotors.domain.CarPart;
import com.otomotors.repository.CarPartRepository;
import com.otomotors.repository.CarPartWithEmbedding;
import com.otomotors.web.dto.SearchHit;

@Service
public class SemanticSearchService {

	private final CarPartRepository carPartRepository;
	private final OpenAiEmbeddingService openAiEmbeddingService;
	private final ObjectMapper objectMapper;

	public SemanticSearchService(
			CarPartRepository carPartRepository,
			OpenAiEmbeddingService openAiEmbeddingService,
			ObjectMapper objectMapper) {
		this.carPartRepository = carPartRepository;
		this.openAiEmbeddingService = openAiEmbeddingService;
		this.objectMapper = objectMapper;
	}

	public List<SearchHit> search(String query, int topK) {
		if (!StringUtils.hasText(query)) {
			throw new IllegalArgumentException("query must not be blank");
		}
		if (topK <= 0) {
			throw new IllegalArgumentException("topK must be positive");
		}
		double[] queryVector = openAiEmbeddingService.embedQuery(query.trim());
		List<CarPartWithEmbedding> rows = carPartRepository.findAllWithEmbedding();
		List<ScoredPart> scored = new ArrayList<>();
		for (CarPartWithEmbedding row : rows) {
			if (!StringUtils.hasText(row.embeddingJson())) {
				continue;
			}
			double[] rowVector;
			try {
				rowVector = parseEmbeddingJson(row.embeddingJson());
			}
			catch (JsonProcessingException e) {
				continue;
			}
			if (rowVector.length != queryVector.length) {
				continue;
			}
			double score = CosineSimilarity.compute(queryVector, rowVector);
			if (Double.isNaN(score)) {
				continue;
			}
			scored.add(new ScoredPart(row.part(), score));
		}
		scored.sort(Comparator.comparingDouble(ScoredPart::score).reversed());
		List<SearchHit> out = new ArrayList<>(Math.min(topK, scored.size()));
		for (int i = 0; i < scored.size() && i < topK; i++) {
			ScoredPart sp = scored.get(i);
			out.add(new SearchHit(sp.part(), sp.score()));
		}
		return out;
	}

	private double[] parseEmbeddingJson(String json) throws JsonProcessingException {
		float[] floats = objectMapper.readValue(json.trim(), float[].class);
		double[] doubles = new double[floats.length];
		for (int i = 0; i < floats.length; i++) {
			doubles[i] = floats[i];
		}
		return doubles;
	}

	private record ScoredPart(CarPart part, double score) {
	}
}
