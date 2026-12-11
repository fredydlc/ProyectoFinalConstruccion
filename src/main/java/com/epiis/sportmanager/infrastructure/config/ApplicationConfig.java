package com.epiis.sportmanager.infrastructure.config;

import com.epiis.sportmanager.application.ports.out.PublicadorVivo;
import com.epiis.sportmanager.application.ports.out.RepositorioPartidos;
import com.epiis.sportmanager.application.ports.out.RepositorioPosiciones;
import com.epiis.sportmanager.application.ports.out.RepositorioResultados;
import com.epiis.sportmanager.application.ports.out.RepositorioResultadosEnVivo;
import com.epiis.sportmanager.application.usecase.CalcularTablaPosicionesUseCaseImpl;
import com.epiis.sportmanager.application.usecase.IncorporarDisciplinaUseCaseImpl;
import com.epiis.sportmanager.application.usecase.PublicarMarcadorVivoUseCaseImpl;
import com.epiis.sportmanager.application.usecase.RegistrarResultadoOficialUseCaseImpl;
import com.epiis.sportmanager.domain.model.reglas.ReglaPuntuacionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Configuracion de los beans de la capa de aplicacion.
 *
 * <p>Los casos de uso viven en {@code application.usecase} como clases
 * finales de Java puro, sin anotaciones de Spring (regla de dependencia
 * del Cap. II). Esta clase de infraestructura es la unica que conoce
 * las implementaciones concretas y las conecta con los puertos de
 * salida materializados por los adaptadores de FASE 3.</p>
 *
 * <p>{@code @EnableScheduling} activa el procesador periodico del
 * Outbox ({@link com.epiis.sportmanager.infrastructure.messaging.OutboxEventPublisher}),
 * que publica al bus RabbitMQ los eventos pendientes.</p>
 */
@Configuration
@EnableScheduling
public class ApplicationConfig {

    @Bean
    public ReglaPuntuacionFactory reglaPuntuacionFactory() {
        return new ReglaPuntuacionFactory();
    }

    @Bean
    public RegistrarResultadoOficialUseCaseImpl registrarResultadoOficialUseCase(
        RepositorioResultados repositorioResultados,
        RepositorioPartidos repositorioPartidos) {
        return new RegistrarResultadoOficialUseCaseImpl(
            repositorioResultados, repositorioPartidos);
    }

    @Bean
    public PublicarMarcadorVivoUseCaseImpl publicarMarcadorVivoUseCase(
        RepositorioResultadosEnVivo repositorioVivo,
        RepositorioPartidos repositorioPartidos,
        PublicadorVivo publicadorVivo) {
        return new PublicarMarcadorVivoUseCaseImpl(
            repositorioVivo, repositorioPartidos, publicadorVivo);
    }

    @Bean
    public CalcularTablaPosicionesUseCaseImpl calcularTablaPosicionesUseCase(
        RepositorioPartidos repositorioPartidos,
        RepositorioResultados repositorioResultados,
        RepositorioPosiciones repositorioPosiciones,
        ReglaPuntuacionFactory reglaPuntuacionFactory) {
        return new CalcularTablaPosicionesUseCaseImpl(
            repositorioPartidos, repositorioResultados,
            repositorioPosiciones, reglaPuntuacionFactory);
    }

    @Bean
    public IncorporarDisciplinaUseCaseImpl incorporarDisciplinaUseCase(
        ReglaPuntuacionFactory reglaPuntuacionFactory) {
        return new IncorporarDisciplinaUseCaseImpl(reglaPuntuacionFactory);
    }
}
