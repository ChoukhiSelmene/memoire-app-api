package com.app.nidai;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Démarre un PostgreSQL éphémère dans Docker pour les tests.
 * <p>
 * {@code @ServiceConnection} branche automatiquement la datasource Spring
 * sur ce conteneur : aucune variable DB_* n'est nécessaire.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer(DockerImageName.parse("postgres:15-alpine"));
    }
}
