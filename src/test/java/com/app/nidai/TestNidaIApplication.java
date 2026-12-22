package com.app.nidai;

import org.springframework.boot.SpringApplication;

/**
 * Lance l'application en local avec un PostgreSQL éphémère (Testcontainers).
 * <p>
 * Usage : {@code ./mvnw spring-boot:test-run} (Docker doit être joignable).
 */
public class TestNidaIApplication {

    public static void main(String[] args) {
        SpringApplication.from(NidaIApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }
}
