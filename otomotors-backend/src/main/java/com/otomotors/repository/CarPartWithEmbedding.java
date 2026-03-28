package com.otomotors.repository;

import com.otomotors.domain.CarPart;

public record CarPartWithEmbedding(CarPart part, String embeddingJson) {
}
