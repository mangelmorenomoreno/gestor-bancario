package com.gestorbancario.clientes.infrastructure.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.gestorbancario.clientes")
@EntityScan(basePackages = "com.gestorbancario.clientes.crosscutting.persistence")
@EnableJpaRepositories(basePackages = "com.gestorbancario.clientes.crosscutting.persistence")
public class GestorClientesApplication {

    public static void main(String[] args) {

        SpringApplication.run(GestorClientesApplication.class, args);

    }

}
