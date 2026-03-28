package com.otomotors.web.dto;

import java.util.List;

import org.springframework.data.domain.Page;

import com.otomotors.domain.CarPart;

/**
 * Explicit JSON shape for paginated parts. Returning {@link Page} directly often breaks Jackson
 * because {@code Page} extends {@code Iterable} and triggers incorrect serialization.
 */
public record PartsPageResponse(
		List<CarPart> content,
		long totalElements,
		int totalPages,
		int number,
		int size,
		boolean first,
		boolean last,
		boolean empty) {

	public static PartsPageResponse from(Page<CarPart> page) {
		return new PartsPageResponse(
				page.getContent(),
				page.getTotalElements(),
				page.getTotalPages(),
				page.getNumber(),
				page.getSize(),
				page.isFirst(),
				page.isLast(),
				page.isEmpty());
	}
}
