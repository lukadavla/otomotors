package com.otomotors.web;

import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.otomotors.service.SemanticSearchService;
import com.otomotors.web.dto.SearchHit;
import com.otomotors.web.dto.SearchRequest;

@RestController
@RequestMapping("/api")
public class SearchController {

	private final SemanticSearchService semanticSearchService;

	public SearchController(SemanticSearchService semanticSearchService) {
		this.semanticSearchService = semanticSearchService;
	}

	@PostMapping("/search")
	public List<SearchHit> search(@RequestBody(required = false) SearchRequest request) {
		if (request == null) {
			throw new IllegalArgumentException("JSON body is required, e.g. {\"query\":\"...\",\"topK\":5}");
		}
		int topK = request.topK() != null ? request.topK() : 10;
		return semanticSearchService.search(request.query(), topK);
	}
}
