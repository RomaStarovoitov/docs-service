package ru.starovoitov.docsservice.config;

import liquibase.integration.spring.SpringLiquibase;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    @Bean
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource.document")
    public DataSource documentDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean
    @ConfigurationProperties(prefix = "spring.datasource.registry")
    public DataSource registryDataSource() {
        return DataSourceBuilder.create().build();
    }

    // Liquibase для основной базы
    @Bean
    public SpringLiquibase liquibaseDocument(@Qualifier("documentDataSource") DataSource dataSource) {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(dataSource);
//        liquibase.setClearCheckSums(true);
        liquibase.setChangeLog("classpath:liquibase/for_documents_db/changelog.xml");
        return liquibase;
    }

    // Liquibase для реестра
    @Bean
    public SpringLiquibase liquibaseRegistry(@Qualifier("registryDataSource") DataSource dataSource) {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(dataSource);
//        liquibase.setClearCheckSums(true);
        liquibase.setChangeLog("classpath:liquibase/for_registry_db/changelog.xml");
        return liquibase;
    }
}
