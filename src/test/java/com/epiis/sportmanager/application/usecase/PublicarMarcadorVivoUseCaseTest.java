package com.epiis.sportmanager.application.usecase;

import com.epiis.sportmanager.application.dto.MarcadorVivoDTO;
import com.epiis.sportmanager.application.dto.PublicarMarcadorVivoCommand;
import com.epiis.sportmanager.application.ports.out.PublicadorVivo;
import com.epiis.sportmanager.application.ports.out.RepositorioPartidos;
import com.epiis.sportmanager.application.ports.out.RepositorioResultadosEnVivo;
import com.epiis.sportmanager.domain.model.aggregates.Partido;
import com.epiis.sportmanager.domain.model.aggregates.ResultadoEnVivo;
import com.epiis.sportmanager.domain.model.valueobjects.CategoriaId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.EquipoId;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * TC-03 (Cap. III Tabla 6) - Publicacion en vivo sobrevive a fallo
 * transitorio del bus de eventos.
 *
 * <p>Precondiciones: partido en curso, PublicadorVivo activo, RabbitMQ
 * detenido temporalmente.</p>
 *
 * <p>Entrada: arbitro envia 10 actualizaciones de marcador en 60
 * segundos mientras RabbitMQ esta caido.</p>
 *
 * <p>Resultado esperado:</p>
 * <ul>
 *   <li>Circuit Breaker abre tras 5 fallos.</li>
 *   <li>Las actualizaciones se encolan en Outbox (via repositorio).</li>
 *   <li>Al recuperar RabbitMQ, todas se publican sin duplicados.</li>
 *   <li>El marcador en vivo nunca se pierde.</li>
 * </ul>
 *
 * <p>Este test verifica la parte del caso de uso: el PublicadorVivo
 * mock falla pero el caso de uso persiste el agregado y no lanza
 * excepcion. La verificacion del Circuit Breaker real con Resilience4j
 * se realiza en {@code WebSocketPublicadorVivoAdapterTest} (test de
 * infraestructura, no incluido aqui).</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TC-03: PublicarMarcadorVivo - resiliencia ante fallo del bus")
class PublicarMarcadorVivoUseCaseTest {

    @Mock
    private RepositorioResultadosEnVivo repositorioVivo;

    @Mock
    private RepositorioPartidos repositorioPartidos;

    @Mock
    private PublicadorVivo publicadorVivo;

    @InjectMocks
    private PublicarMarcadorVivoUseCaseImpl useCase;

    private PartidoId partidoId;

    @BeforeEach
    void setUp() {
        partidoId = PartidoId.generar();
        Partido partido = new Partido(
            partidoId,
            EquipoId.generar(),
            EquipoId.generar(),
            CategoriaId.generar(),
            Deporte.FUTBOL,
            Instant.now());
        when(repositorioPartidos.buscarPorId(partidoId)).thenReturn(Optional.of(partido));
    }

    @Test
    @DisplayName("TC-03: cuando PublicadorVivo falla, el marcador se persiste (Outbox) y no se lanza excepcion")
    void publicarMarcadorVivo_falloPublicador_persisteYNoLanza() {
        org.mockito.Mockito.doThrow(new RuntimeException("RabbitMQ caido"))
            .when(publicadorVivo).publicarMarcador(any(), any());

        // Simula 5 actualizaciones mientras el bus esta caido
        for (int i = 1; i <= 5; i++) {
            MarcadorVivoDTO dto = useCase.ejecutar(
                PublicarMarcadorVivoCommand.de(partidoId, i, 0));
            assertThat(dto).isNotNull();
            assertThat(dto.golesLocal()).isEqualTo(i);
        }

        // Verifica que todas las actualizaciones se persistieron en Outbox
        verify(repositorioVivo, times(5)).guardar(any(ResultadoEnVivo.class));
        // Verifica que se intento publicar al PublicadorVivo las 5 veces
        verify(publicadorVivo, times(5)).publicarMarcador(any(), any());
    }

    @Test
    @DisplayName("Publicacion exitosa: persiste marcador y publica via WebSocket")
    void publicarMarcadorVivo_exitoso_persisteYPublica() {
        when(repositorioVivo.buscarPorPartido(partidoId))
            .thenReturn(Optional.empty());

        MarcadorVivoDTO dto = useCase.ejecutar(
            PublicarMarcadorVivoCommand.de(partidoId, 1, 0));

        assertThat(dto.golesLocal()).isEqualTo(1);
        assertThat(dto.golesVisitante()).isEqualTo(0);
        assertThat(dto.actualizadoEn()).isNotNull();

        ArgumentCaptor<ResultadoEnVivo> captor = ArgumentCaptor.forClass(ResultadoEnVivo.class);
        verify(repositorioVivo).guardar(captor.capture());
        ResultadoEnVivo vivo = captor.getValue();
        assertThat(vivo.publicado()).isTrue();
        assertThat(vivo.eventos()).hasSize(1);

        verify(publicadorVivo).publicarMarcador(any(), any());
    }

    @Test
    @DisplayName("Actualizaciones consecutivas acumulan eventos en el agregado")
    void actualizacionesConsecutivas_acumulanEventos() {
        when(repositorioVivo.buscarPorPartido(partidoId))
            .thenReturn(Optional.empty())
            .thenReturn(Optional.of(ResultadoEnVivo.crear(partidoId, Deporte.FUTBOL)));

        // Primera actualizacion crea el resultado en vivo
        useCase.ejecutar(PublicarMarcadorVivoCommand.de(partidoId, 1, 0));
        // Segunda actualizacion recupera y actualiza
        useCase.ejecutar(PublicarMarcadorVivoCommand.de(partidoId, 2, 1));

        verify(repositorioVivo, times(2)).guardar(any(ResultadoEnVivo.class));
        verify(publicadorVivo, times(2)).publicarMarcador(any(), any());
    }

    @Test
    @DisplayName("DTO incluye correlationId del comando en el evento persistido")
    void publicarMarcadorVivo_propagaCorrelationId() {
        when(repositorioVivo.buscarPorPartido(partidoId))
            .thenReturn(Optional.empty());
        com.epiis.sportmanager.domain.model.valueobjects.CorrelationId corr =
            com.epiis.sportmanager.domain.model.valueobjects.CorrelationId.generar();

        useCase.ejecutar(new PublicarMarcadorVivoCommand(partidoId, 1, 0, corr));

        ArgumentCaptor<ResultadoEnVivo> captor = ArgumentCaptor.forClass(ResultadoEnVivo.class);
        verify(repositorioVivo).guardar(captor.capture());
        assertThat(captor.getValue().eventos().get(0).correlationId()).isEqualTo(corr);
    }
}
