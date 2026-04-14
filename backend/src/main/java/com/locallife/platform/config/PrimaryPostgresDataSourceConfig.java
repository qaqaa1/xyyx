package com.locallife.platform.config;

import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * 必须显式注册为主数据源：否则 Spring Boot 在已有 {@code mysqlDataSource} 时会跳过
 * {@code spring.datasource}，导致 PgVectorStore 把 MySQL 当成 PG 执行 {@code CREATE EXTENSION}。
 */
@Configuration
public class PrimaryPostgresDataSourceConfig {

    @Bean
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSourceProperties postgresDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    public DataSource dataSource(DataSourceProperties postgresDataSourceProperties) {
        return postgresDataSourceProperties.initializeDataSourceBuilder().build();
    }

    /** 主库为 PG；排除 DataSourceAutoConfiguration 后需显式注册，供演示向量清理等 SQL 使用 */
    @Bean
    @Primary
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
