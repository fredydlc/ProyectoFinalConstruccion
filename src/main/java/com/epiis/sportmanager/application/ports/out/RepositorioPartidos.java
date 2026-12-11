package com.epiis.sportmanager.application.ports.out;

import com.epiis.sportmanager.domain.model.aggregates.Partido;
import com.epiis.sportmanager.domain.model.valueobjects.CategoriaId;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida: repositorio del agregado {@link Partido}.
 *
 * <p>Permite a los casos de uso consultar partidos ya finalizados para
 * recalcular tablas de posiciones y verificar que un partido existe
 * antes de publicar su resultado oficial.</p>
 */
public interface RepositorioPartidos {

    Optional<Partido> buscarPorId(PartidoId id);

    /**
     * Lista los partidos finalizados de una categoria cuyo resultado
     * oficial ya ha sido publicado.
     *
     * <p>Usado por {@code CalcularTablaPosiciones} para recalcular la
     * tabla completa desde los resultados oficiales persistidos.</p>
     *
     * @param categoriaId categoria.
     * @return partidos finalizados con resultado oficial.
     */
    List<Partido> listarFinalizadosPorCategoria(CategoriaId categoriaId);

    void guardar(Partido partido);
}
