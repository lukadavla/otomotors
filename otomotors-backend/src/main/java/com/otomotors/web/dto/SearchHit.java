package com.otomotors.web.dto;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.otomotors.domain.CarPart;

public final class SearchHit {

	private final CarPart part;
	private final double score;

	public SearchHit(CarPart part, double score) {
		this.part = part;
		this.score = score;
	}

	@JsonUnwrapped
	public CarPart getPart() {
		return part;
	}

	public double getScore() {
		return score;
	}
}
