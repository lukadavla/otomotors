package com.otomotors.domain;

import java.math.BigDecimal;

public record CarPart(
		Long id,
		String sku,
		String exactSku,
		String titleKa,
		String finaName,
		String make,
		String model,
		String category,
		Integer yearFrom,
		Integer yearTo,
		String partTypeEn,
		String oemNumber,
		String compatibleYears,
		String brand,
		String trimLevels,
		String crossRefSkus,
		BigDecimal price,
		Integer stock,
		String shelf,
		String imageUrl) {
}
