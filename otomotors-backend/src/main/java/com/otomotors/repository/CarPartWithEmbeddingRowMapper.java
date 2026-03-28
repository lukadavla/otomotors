package com.otomotors.repository;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

final class CarPartWithEmbeddingRowMapper implements RowMapper<CarPartWithEmbedding> {

	static final CarPartWithEmbeddingRowMapper INSTANCE = new CarPartWithEmbeddingRowMapper();

	private CarPartWithEmbeddingRowMapper() {
	}

	@Override
	public CarPartWithEmbedding mapRow(ResultSet rs, int rowNum) throws SQLException {
		var part = CarPartRowMapper.INSTANCE.mapRow(rs, rowNum);
		return new CarPartWithEmbedding(part, rs.getString("embedding"));
	}
}
