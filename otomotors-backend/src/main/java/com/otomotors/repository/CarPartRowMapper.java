package com.otomotors.repository;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.otomotors.domain.CarPart;

final class CarPartRowMapper implements RowMapper<CarPart> {

	static final CarPartRowMapper INSTANCE = new CarPartRowMapper();

	private CarPartRowMapper() {
	}

	@Override
	public CarPart mapRow(ResultSet rs, int rowNum) throws SQLException {
		return new CarPart(
				rs.getLong("id"),
				rs.getString("sku"),
				rs.getString("exact_sku"),
				rs.getString("title_ka"),
				rs.getString("fina_name"),
				rs.getString("make"),
				rs.getString("model"),
				rs.getString("category"),
				(Integer) rs.getObject("year_from"),
				(Integer) rs.getObject("year_to"),
				rs.getString("part_type_en"),
				rs.getString("oem_number"),
				rs.getString("compatible_years"),
				rs.getString("brand"),
				rs.getString("trim_levels"),
				rs.getString("cross_ref_skus"),
				rs.getBigDecimal("price"),
				(Integer) rs.getObject("stock"),
				rs.getString("shelf"),
				rs.getString("image_url"));
	}
}
