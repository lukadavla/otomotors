package com.otomotors.web;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.otomotors.domain.CarPart;
import com.otomotors.service.PartService;
import com.otomotors.web.dto.PartsPageResponse;

@RestController
@RequestMapping("/api/parts")
public class PartsController {

	private final PartService partService;

	public PartsController(PartService partService) {
		this.partService = partService;
	}

	@GetMapping
	public PartsPageResponse list(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		if (page < 0) {
			throw new IllegalArgumentException("page must be >= 0");
		}
		return PartsPageResponse.from(partService.findAll(PageRequest.of(page, Math.max(1, size))));
	}

	@GetMapping("/{id}")
	public ResponseEntity<CarPart> getById(@PathVariable long id) {
		return partService.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
	}
}
