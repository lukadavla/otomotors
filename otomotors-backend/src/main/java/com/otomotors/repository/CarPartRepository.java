package com.otomotors.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.otomotors.domain.CarPart;

@Repository
public class CarPartRepository {

	private static final String PART_COLUMNS_NO_EMBED = """
			id, sku, exact_sku, title_ka, fina_name, make, model, category, year_from, year_to,
			part_type_en, oem_number, compatible_years, brand, trim_levels, cross_ref_skus,
			price, stock, shelf, image_url
			""";

	private final JdbcTemplate jdbcTemplate;

	public CarPartRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public Page<CarPart> findAll(Pageable pageable) {
		Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM dbo.CarParts", Long.class);
		long totalElements = total == null ? 0L : total;
		String sql = """
				SELECT %s
				FROM dbo.CarParts
				ORDER BY id
				OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
				""".formatted(PART_COLUMNS_NO_EMBED);
		List<CarPart> content = jdbcTemplate.query(
				sql,
				CarPartRowMapper.INSTANCE,
				pageable.getOffset(),
				pageable.getPageSize());
		return new PageImpl<>(content, pageable, totalElements);
	}

	public Optional<CarPart> findById(long id) {
		String sql = "SELECT %s FROM dbo.CarParts WHERE id = ?".formatted(PART_COLUMNS_NO_EMBED);
		List<CarPart> rows = jdbcTemplate.query(sql, CarPartRowMapper.INSTANCE, id);
		if (rows.isEmpty()) {
			return Optional.empty();
		}
		return Optional.of(rows.get(0));
	}

	public List<CarPartWithEmbedding> findAllWithEmbedding() {
		String sql = """
				SELECT %s, embedding
				FROM dbo.CarParts
				WHERE embedding IS NOT NULL
				""".formatted(PART_COLUMNS_NO_EMBED);
		return jdbcTemplate.query(sql, CarPartWithEmbeddingRowMapper.INSTANCE);
	}
}
