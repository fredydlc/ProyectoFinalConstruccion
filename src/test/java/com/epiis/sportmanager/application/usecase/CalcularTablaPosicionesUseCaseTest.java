package com.epiis.sportmanager.application.usecase;

import com.epiis.sportmanager.application.dto.CalcularTablaPosicionesQuery;
import com.epiis.sportmanager.application.dto.TablaPosicionesDTO;
import com.epiis.sportmanager.application.ports.out.RepositorioPartidos;
import com.epiis.sportmanager.application.ports.out.RepositorioPosiciones;
import com.epiis.sportmanager.application.ports.out.RepositorioResultados;
import com.epiis.sportmanager.domain.model.aggregates.Partido;
import com.epiis.sportmanager.domain.model.aggregates.ResultadoOficial;
import com.epiis.sportmanager.domain.model.valueobjects.CategoriaId;
import com.epiis.sportmanager.domain.model.valueobjects.CorrelationId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.EquipoId;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import com.epiis.sportmanager.domain.model.reglas.ReglaPuntuacionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test del caso de uso {@code CalcularTablaPosiciones} (P-03 Cap. I
 * Tabla 1): el calculo de la tabla se unifica contra
 * {@code ReglaPuntuacion}, sin duplicar logica entre PosicionService y
 * ResultadoService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CalcularTablaPosicionesUseCase - P-03 sin duplicacion de logica")
class CalcularTablaPosicionesUseCaseTest {

    @Mock
    private RepositorioPartidos repositorioPartidos;

    @Mock
    private RepositorioResultados repositorioResultados;

    @Mock
    private RepositorioPosiciones repositorioPosiciones;

    @Spy
    private ReglaPuntuacionFactory factory = new ReglaPuntuacionFactory();

    @InjectMocks
    private CalcularTablaPosicionesUseCaseImpl useCase;

    private CategoriaId categoriaId;
    private EquipoId equipoLocal;
    private EquipoId equipoVisitante;

    @BeforeEach
    void setUp() {
        categoriaId = CategoriaId.generar();
        equipoLocal = EquipoId.generar();
        equipoVisitante = EquipoId.generar();
    }

    @Test
    @DisplayName("Tabla calculada: equipo ganador tiene 3 puntos, perdedor 0")
    void calcular_ganadorTresPuntos_perdedorCero() {
        PartidoId partidoId = PartidoId.generar();
        Partido partido = new Partido(
            partidoId, equipoLocal, equipoVisitante, categoriaId, Deporte.FUTBOL, Instant.now());
        partido.iniciar();
        partido.actualizarMarcador(Marcador.de(2, 1));
        partido.finalizar();
        ResultadoOficial resultado = ResultadoOficial.publicar(
            partidoId, Deporte.FUTBOL, Marcador.de(2, 1), CorrelationId.generar());

        when(repositorioPartidos.listarFinalizadosPorCategoria(categoriaId))
            .thenReturn(List.of(partido));
        when(repositorioResultados.buscarPorPartido(partidoId))
            .thenReturn(Optional.of(resultado));
        TablaPosicionesDTO tabla = useCase.ejecutar(
            new CalcularTablaPosicionesQuery(categoriaId, Deporte.FUTBOL));

        assertThat(tabla.categoriaId()).isEqualTo(categoriaId);
        assertThat(tabla.posiciones()).hasSize(2);
        assertThat(tabla.posiciones().get(0).puntosTabla()).isEqualTo(3);
        assertThat(tabla.posiciones().get(0).partidosGanados()).isEqualTo(1);
        assertThat(tabla.posiciones().get(1).puntosTabla()).isEqualTo(0);
        assertThat(tabla.posiciones().get(1).partidosPerdidos()).isEqualTo(1);

        verify(repositorioPosiciones, org.mockito.Mockito.times(2)).guardar(any());
    }

    @Test
    @DisplayName("Tabla vacia si no hay partidos finalizados")
    void calcular_sinPartidos_tablaVacia() {
        when(repositorioPartidos.listarFinalizadosPorCategoria(categoriaId))
            .thenReturn(List.of());

        TablaPosicionesDTO tabla = useCase.ejecutar(
            new CalcularTablaPosicionesQuery(categoriaId, Deporte.FUTBOL));

        assertThat(tabla.posiciones()).isEmpty();
    }

    @Test
    @DisplayName("Tabla ordenada por puntos descendente")
    void calcular_ordenadaPorPuntosDesc() {
        PartidoId p1 = PartidoId.generar();
        PartidoId p2 = PartidoId.generar();
        PartidoId p3 = PartidoId.generar();
        // Equipo A gana ambos: 6 puntos
        // Equipo C: gana uno, pierde uno: 3 puntos
        // Equipo B pierde ambos: 0 puntos
        EquipoId equipoC = EquipoId.generar();
        Partido partido1 = new Partido(p1, equipoLocal, equipoVisitante, categoriaId, Deporte.FUTBOL, Instant.now());
        partido1.iniciar(); partido1.actualizarMarcador(Marcador.de(2, 0)); partido1.finalizar();
        Partido partido2 = new Partido(p2, equipoLocal, equipoC, categoriaId, Deporte.FUTBOL, Instant.now());
        partido2.iniciar(); partido2.actualizarMarcador(Marcador.de(1, 0)); partido2.finalizar();
        Partido partido3 = new Partido(p3, equipoC, equipoVisitante, categoriaId, Deporte.FUTBOL, Instant.now());
        partido3.iniciar(); partido3.actualizarMarcador(Marcador.de(1, 0)); partido3.finalizar();

        ResultadoOficial r1 = ResultadoOficial.publicar(p1, Deporte.FUTBOL, Marcador.de(2, 0), CorrelationId.generar());
        ResultadoOficial r2 = ResultadoOficial.publicar(p2, Deporte.FUTBOL, Marcador.de(1, 0), CorrelationId.generar());
        ResultadoOficial r3 = ResultadoOficial.publicar(p3, Deporte.FUTBOL, Marcador.de(1, 0), CorrelationId.generar());

        when(repositorioPartidos.listarFinalizadosPorCategoria(categoriaId))
            .thenReturn(List.of(partido1, partido2, partido3));
        when(repositorioResultados.buscarPorPartido(p1)).thenReturn(Optional.of(r1));
        when(repositorioResultados.buscarPorPartido(p2)).thenReturn(Optional.of(r2));
        when(repositorioResultados.buscarPorPartido(p3)).thenReturn(Optional.of(r3));
        TablaPosicionesDTO tabla = useCase.ejecutar(
            new CalcularTablaPosicionesQuery(categoriaId, Deporte.FUTBOL));

        assertThat(tabla.posiciones()).hasSize(3);
        assertThat(tabla.posiciones().get(0).puntosTabla()).isEqualTo(6);
        assertThat(tabla.posiciones().get(1).puntosTabla()).isEqualTo(3);
        assertThat(tabla.posiciones().get(2).puntosTabla()).isEqualTo(0);
    }
}
