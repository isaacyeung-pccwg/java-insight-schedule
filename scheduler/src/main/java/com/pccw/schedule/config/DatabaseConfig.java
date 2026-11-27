package com.pccw.schedule.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class DatabaseConfig {

  @Bean
  @Primary
  @ConfigurationProperties(prefix = "spring.datasource")
  public DataSourceProperties dataSourceProperties() {
    return new DataSourceProperties();
  }

  @Bean
  @Primary
  @ConfigurationProperties("spring.datasource.hikari")
  public DataSource dataSource() {
    return dataSourceProperties().initializeDataSourceBuilder().build();
  }

  @Bean
  @ConfigurationProperties(prefix = "spring.insight-datasource")
  public DataSourceProperties insightDataSourceProperties() {
    return new DataSourceProperties();
  }

  @Bean
  @ConfigurationProperties("spring.insight-datasource.hikari")
  public DataSource insightDataSource() {
    return insightDataSourceProperties().initializeDataSourceBuilder().build();
  }

  @Bean
  public NamedParameterJdbcTemplate insightJdbcTemplate(
      @Qualifier("insightDataSource") DataSource insightDataSource) {
    return new NamedParameterJdbcTemplate(insightDataSource);
  }
}
