package com.epiis.sportmanager.application.ports.out;

import com.epiis.sportmanager.domain.model.aggregates.Posicion;
import com.epiis.sportmanager.domain.model.valueobjects.CategoriaId;
import com.epiis.sportmanager.domain.model.valueobjects.EquipoId;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida: repositorio del agregado {@link Posicion}.
 *
 * <p>Mantiene la tabla de posiciones por categoria. El caso de uso
 * {@code CalcularTablaPosiciones} consulta las posiciones actuales,
 * aplica los resultados pendientes via {@link com.epiis.sportmanager.domain.model.reglas.ReglaPuntuacion}
 * y persiste las posiciones actualizadas con bloqueo optimista.</p>
 *
 * <p>La refactorizacion P-03 (Cap. I Tabla 1) elimina la duplicacion
 * de logica de calculo: el unico punto del sistema que actualiza
 * posiciones es el caso de uso, invocando la misma abstraccion
 * {@code ReglaPuntuacion} que usa {@code ResultadoService}.</p>
 */
public interface RepositorioPosiciones {

    /**
     * Persiste una posicion actualizada con bloqueo optimista.
     *
     * @param posicion agregado a persistir.
     */
    void guardar(Posicion posicion);

    /**
     * Busca la posicion de un equipo dentro de una categoria.
     *
     * @param categoriaId categoria.
     * @param equipoId equipo.
     * @return la posicion si existe; {@code Optional.empty()} si el
     *         equipo aun no ha jugado partidos en la categoria.
     */
    Optional<Posicion> buscar(CategoriaId categoriaId, EquipoId equipoId);

    /**
     * Lista todas las posiciones de una categoria, ordenadas por
     * puntos descendente, diferencia de puntos descendente y partidos
     * ganados descendente (criterios de desempate deportivos estandar).
     *
     * @param categoriaId categoria.
     * @return lista de posiciones ordenada por clasificacion; vacia si
     *         la categoria no tiene resultados registrados.
     */
    List<Posicion> listarPorCategoria(CategoriaId categoriaId);
}
