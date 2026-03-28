package com.otomotors.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import com.zaxxer.hikari.HikariDataSource;

@Configuration
public class DataSourceConfiguration {

	@Bean
	public DataSource dataSource(
			@Value("${spring.datasource.url}") String url,
			@Value("${spring.datasource.username:}") String username,
			@Value("${spring.datasource.password:}") String password,
			@Value("${spring.datasource.driver-class-name}") String driverClassName) {
		var ds = new HikariDataSource();
		String jdbcUrl = url;
		if (!StringUtils.hasText(username) && !StringUtils.hasText(password)) {
			if (!jdbcUrl.contains("integratedSecurity=")) {
				jdbcUrl = jdbcUrl.endsWith(";") ? jdbcUrl + "integratedSecurity=true" : jdbcUrl + ";integratedSecurity=true";
			}
		}
		ds.setJdbcUrl(jdbcUrl);
		ds.setDriverClassName(driverClassName);
		if (StringUtils.hasText(username)) {
			ds.setUsername(username);
		}
		if (StringUtils.hasText(password)) {
			ds.setPassword(password);
		}
		return ds;
	}
}
