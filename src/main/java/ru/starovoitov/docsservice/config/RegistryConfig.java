package ru.starovoitov.docsservice.config;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
@EnableJpaRepositories(
        basePackages = "ru.starovoitov.docsservice.repository.registry",
        entityManagerFactoryRef = "registryEntityManagerFactory",
        transactionManagerRef = "registryTransactionManager"
)
public class RegistryConfig {

    @Bean
    public LocalContainerEntityManagerFactoryBean registryEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("registryDataSource") DataSource dataSource) {
        return builder
                .dataSource(dataSource)
                .packages("ru.starovoitov.docsservice.model.registry")
                .build();
    }

    @Bean
    public PlatformTransactionManager registryTransactionManager(
            @Qualifier("registryEntityManagerFactory") EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
