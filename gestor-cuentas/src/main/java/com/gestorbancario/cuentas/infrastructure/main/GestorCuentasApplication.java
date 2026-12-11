package com.gestorbancario.cuentas.infrastructure.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.gestorbancario.cuentas")
@EntityScan(basePackages = "com.gestorbancario.cuentas.crosscutting.persistence")
@EnableJpaRepositories(basePackages = "com.gestorbancario.cuentas.crosscutting.persistence")
public class GestorCuentasApplication {

    public static void main(String[] args) {

        SpringApplication.run(GestorCuentasApplication.class, args);

    }

}
