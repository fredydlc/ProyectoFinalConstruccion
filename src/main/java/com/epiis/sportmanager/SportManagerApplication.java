package com.epiis.sportmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del monolito modular hexagonal SportManager.
 *
 * <p>La anotacion {@code @SpringBootApplication} vive en el borde exterior
 * (capa de infraestructura). El nucleo de dominio
 * ({@code com.epiis.sportmanager.domain}) no depende de Spring y podria
 * ejecutarse en cualquier contexto Java 21+. La separacion de paquetes
 * refleja el diagrama TO-BE del Capitulo II del informe tecnico.</p>
 */
@SpringBootApplication
public class SportManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(SportManagerApplication.class, args);
    }
}
