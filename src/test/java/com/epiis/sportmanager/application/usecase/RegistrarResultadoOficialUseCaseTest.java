package com.epiis.sportmanager.application.usecase;

import com.epiis.sportmanager.application.dto.RegistrarResultadoOficialCommand;
import com.epiis.sportmanager.application.dto.ResultadoOficialDTO;
import com.epiis.sportmanager.application.ports.out.RepositorioPartidos;
import com.epiis.sportmanager.application.ports.out.RepositorioResultados;
import com.epiis.sportmanager.domain.exceptions.ResultadoYaPublicadoException;
import com.epiis.sportmanager.domain.model.aggregates.Partido;
import com.epiis.sportmanager.domain.model.aggregates.ResultadoOficial;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * TC-01 (Cap. III Tabla 6) - parte de integracion:
 * verifica el caso de uso {@code RegistrarResultadoOficial} con dobles
 * Mocktito de los puertos de salida.
 *
 * <p>Verifica:</p>
 * <ul>
 *   <li>El caso de uso persiste el agregado via {@code RepositorioResultados.guardar}.</li>
 *   <li>Rechaza duplicados antes de crear el agregado (no persiste nada en ese caso).</li>
 *   <li>Recupera el partido para obtener el deporte.</li>
 *   <li>El DTO devuelto incluye correlationId y eventos emitidos.</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TC-01: RegistrarResultadoOficialUseCase - integracion")
class RegistrarResultadoOficialUseCaseTest {

    @Mock
    private RepositorioResultados repositorioResultados;

    @Mock
    private RepositorioPartidos repositorioPartidos;

    @InjectMocks
    private RegistrarResultadoOficialUseCaseImpl useCase;

    private PartidoId partidoId;
    private Partido partido;

    @BeforeEach
    void setUp() {
        partidoId = PartidoId.generar();
        CategoriaId categoriaId = CategoriaId.generar();
        partido = new Partido(
            partidoId,
            EquipoId.generar(),
            EquipoId.generar(),
            categoriaId,
            Deporte.FUTBOL,
            Instant.now());
    }

    @Test
    @DisplayName("Ejecutar exitoso: persiste resultado oficial y devuelve DTO con evento")
    void ejecutar_exitoso_persisteYDevuelveDto() {
        when(repositorioPartidos.buscarPorId(partidoId)).thenReturn(Optional.of(partido));
        when(repositorioResultados.existeParaPartido(partidoId)).thenReturn(false);

        ResultadoOficialDTO dto = useCase.ejecutar(
            RegistrarResultadoOficialCommand.de(partidoId, 2, 1));

        assertThat(dto).isNotNull();
        assertThat(dto.partidoId()).isEqualTo(partidoId);
        assertThat(dto.golesLocal()).isEqualTo(2);
        assertThat(dto.golesVisitante()).isEqualTo(1);
        assertThat(dto.deporte()).isEqualTo(Deporte.FUTBOL);
        assertThat(dto.publicado()).isTrue();
        assertThat(dto.eventosEmitidos()).containsExactly("ResultadoOficialPublicado");

        ArgumentCaptor<ResultadoOficial> captor = ArgumentCaptor.forClass(ResultadoOficial.class);
        verify(repositorioResultados, times(1)).guardar(captor.capture());
        ResultadoOficial persistido = captor.getValue();
        assertThat(persistido.publicado()).isTrue();
        assertThat(persistido.eventos()).hasSize(1);
    }

    @Test
    @DisplayName("Ejecutar con partido ya con resultado oficial lanza ResultadoYaPublicadoException")
    void ejecutar_duplicado_lanzaExcepcion() {
        when(repositorioResultados.existeParaPartido(partidoId)).thenReturn(true);

        assertThatThrownBy(() -> useCase.ejecutar(
            RegistrarResultadoOficialCommand.de(partidoId, 3, 0)))
            .isInstanceOf(ResultadoYaPublicadoException.class);

        verify(repositorioResultados, never()).guardar(any());
    }

    @Test
    @DisplayName("Ejecutar con partido inexistente lanza IllegalArgumentException")
    void ejecutar_partidoInexistente_lanzaExcepcion() {
        PartidoId inexistente = PartidoId.generar();
        when(repositorioPartidos.buscarPorId(inexistente)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.ejecutar(
            RegistrarResultadoOficialCommand.de(inexistente, 1, 0)))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Partido no encontrado");
    }

    @Test
    @DisplayName("Ejecutar propagates correlationId del comando al evento")
    void ejecutar_propagaCorrelationIdAlEvento() {
        when(repositorioPartidos.buscarPorId(partidoId)).thenReturn(Optional.of(partido));
        when(repositorioResultados.existeParaPartido(partidoId)).thenReturn(false);
        com.epiis.sportmanager.domain.model.valueobjects.CorrelationId corr =
            com.epiis.sportmanager.domain.model.valueobjects.CorrelationId.generar();
        RegistrarResultadoOficialCommand command = new RegistrarResultadoOficialCommand(
            partidoId, 1, 0, corr);

        ResultadoOficialDTO dto = useCase.ejecutar(command);

        ArgumentCaptor<ResultadoOficial> captor = ArgumentCaptor.forClass(ResultadoOficial.class);
        verify(repositorioResultados).guardar(captor.capture());
        ResultadoOficial resultado = captor.getValue();
        assertThat(resultado.eventos().get(0).correlationId()).isEqualTo(corr);
    }
}
