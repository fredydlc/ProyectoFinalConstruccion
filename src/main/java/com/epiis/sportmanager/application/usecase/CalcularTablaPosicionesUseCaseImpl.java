package com.epiis.sportmanager.application.usecase;

import com.epiis.sportmanager.application.dto.CalcularTablaPosicionesQuery;
import com.epiis.sportmanager.application.dto.PosicionDTO;
import com.epiis.sportmanager.application.dto.TablaPosicionesDTO;
import com.epiis.sportmanager.application.mapper.PosicionMapper;
import com.epiis.sportmanager.application.ports.in.CalcularTablaPosicionesUseCase;
import com.epiis.sportmanager.application.ports.out.RepositorioPartidos;
import com.epiis.sportmanager.application.ports.out.RepositorioPosiciones;
import com.epiis.sportmanager.application.ports.out.RepositorioResultados;
import com.epiis.sportmanager.domain.model.aggregates.Partido;
import com.epiis.sportmanager.domain.model.aggregates.Posicion;
import com.epiis.sportmanager.domain.model.aggregates.ResultadoOficial;
import com.epiis.sportmanager.domain.model.reglas.ReglaPuntuacion;
import com.epiis.sportmanager.domain.model.reglas.ReglaPuntuacionFactory;
import com.epiis.sportmanager.domain.model.valueobjects.EquipoId;
import com.epiis.sportmanager.domain.model.valueobjects.Puntos;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementacion del caso de uso {@code CalcularTablaPosiciones}.
 *
 * <p>Recalcula la tabla de posiciones de una categoria aplicando
 * {@code ReglaPuntuacion} a cada resultado oficial publicado. Resuelve
 * el problema P-03 (logica duplicada de posiciones del Cap. I): el
 * unico punto del sistema que actualiza la tabla de posiciones es
 * este caso de uso, invocando la misma abstraccion
 * {@link ReglaPuntuacion} que consume {@code ResultadoService}.</p>
 *
 * <p>Flujo:</p>
 * <ol>
 *   <li>Lista los partidos finalizados de la categoria.</li>
 *   <li>Para cada partido, recupera el {@link ResultadoOficial}.</li>
 *   <li>Aplica {@link ReglaPuntuacion#calcular(ResultadoOficial)} para
 *       obtener los {@link Puntos}.</li>
 *   <li>Recupera o crea la {@link Posicion} de cada equipo y aplica
 *       el resultado via {@link Posicion#aplicarResultado}.</li>
 *   <li>Persiste las posiciones actualizadas con bloqueo optimista.</li>
 *   <li>Devuelve la tabla ordenada por puntos, diferencia y partidos
 *       ganados (criterios de desempate).</li>
 * </ol>
 */
public final class CalcularTablaPosicionesUseCaseImpl
    implements CalcularTablaPosicionesUseCase {

    private final RepositorioPartidos repositorioPartidos;
    private final RepositorioResultados repositorioResultados;
    private final RepositorioPosiciones repositorioPosiciones;
    private final ReglaPuntuacionFactory factoryReglas;

    public CalcularTablaPosicionesUseCaseImpl(
        RepositorioPartidos repositorioPartidos,
        RepositorioResultados repositorioResultados,
        RepositorioPosiciones repositorioPosiciones,
        ReglaPuntuacionFactory factoryReglas) {
        this.repositorioPartidos = Objects.requireNonNull(repositorioPartidos);
        this.repositorioResultados = Objects.requireNonNull(repositorioResultados);
        this.repositorioPosiciones = Objects.requireNonNull(repositorioPosiciones);
        this.factoryReglas = Objects.requireNonNull(factoryReglas);
    }

    @Override
    public TablaPosicionesDTO ejecutar(CalcularTablaPosicionesQuery query) {
        Objects.requireNonNull(query, "query");

        ReglaPuntuacion regla = factoryReglas.crear(query.deporte());

        List<Partido> finalizados = repositorioPartidos
            .listarFinalizadosPorCategoria(query.categoriaId());

        Map<EquipoId, Posicion> posicionesPorEquipo = new HashMap<>();
        for (Partido partido : finalizados) {
            Optional<ResultadoOficial> optResultado =
                repositorioResultados.buscarPorPartido(partido.id());
            if (optResultado.isEmpty()) {
                continue;
            }
            ResultadoOficial resultado = optResultado.get();
            Puntos puntos = regla.calcular(resultado);

            aplicarAPosicion(posicionesPorEquipo, partido, resultado,
                puntos, partido.equipoLocal(), true);
            aplicarAPosicion(posicionesPorEquipo, partido, resultado,
                puntos, partido.equipoVisitante(), false);
        }

        // Persistir y construir DTOs
        List<PosicionDTO> dtos = posicionesPorEquipo.values().stream()
            .peek(repositorioPosiciones::guardar)
            .map(p -> PosicionMapper.aDTO(p, "[Equipo " + p.equipoId() + "]"))
            .sorted(Comparator.comparingInt(PosicionDTO::puntosTabla).reversed()
                .thenComparing(Comparator.comparingInt(PosicionDTO::diferenciaPuntos).reversed())
                .thenComparing(Comparator.comparingInt(PosicionDTO::partidosGanados).reversed()))
            .toList();

        return new TablaPosicionesDTO(query.categoriaId(), dtos);
    }

    private void aplicarAPosicion(Map<EquipoId, Posicion> posiciones,
                                  Partido partido,
                                  ResultadoOficial resultado,
                                  Puntos puntos,
                                  EquipoId equipoId,
                                  boolean esLocal) {
        // La tabla se recalcula desde cero en cada invocacion: se parte de
        // una Posicion nueva y se aplican todos los resultados oficiales.
        // Reutilizar la posicion persistida duplicaria los acumulados en
        // cada consulta (bug de doble conteo).
        Posicion posicion = posiciones.computeIfAbsent(
            equipoId,
            id -> new Posicion(id, partido.categoriaId(), partido.deporte()));
        int anotacionAFavor = esLocal
            ? resultado.marcador().golesLocal()
            : resultado.marcador().golesVisitante();
        int anotacionEnContra = esLocal
            ? resultado.marcador().golesVisitante()
            : resultado.marcador().golesLocal();
        posicion.aplicarResultado(puntos, anotacionAFavor, anotacionEnContra, esLocal);
    }
}
