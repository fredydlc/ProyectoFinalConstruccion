package com.epiis.sportmanager.application.ports.out;

import com.epiis.sportmanager.domain.model.aggregates.ResultadoEnVivo;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;

import java.util.Optional;

/**
 * Puerto de salida: repositorio del agregado {@link ResultadoEnVivo}.
 *
 * <p>Almacena los marcadores en vivo durante el transcurso de los partidos.
 * A diferencia de {@link RepositorioResultados}, este repositorio admite
 * mutacion (el resultado en vivo es mutable por definicion).</p>
 *
 * <p>El control de concurrencia P-04 (Tabla 5 del Cap. III) se aplica
 * aqui: si dos arbitros intentan actualizar el mismo marcador
 * simultaneamente, el bloqueo optimista via {@code version} detecta la
 * colision y rechaza la operacion.</p>
 */
public interface RepositorioResultadosEnVivo {

    /**
     * Persiste o actualiza un resultado en vivo.
     *
     * <p>Si el resultado ya existe, se actualiza con bloqueo optimista:
     * la version persistida debe coincidir con la version esperada; en
     * caso contrario, se lanza excepcion de concurrencia.</p>
     *
     * @param resultado agregado en vivo a persistir.
     */
    void guardar(ResultadoEnVivo resultado);

    /**
     * Busca el resultado en vivo asociado a un partido.
     *
     * @param partidoId identificador del partido.
     * @return el resultado en vivo si el partido esta en curso;
     *         {@code Optional.empty()} si no existe.
     */
    Optional<ResultadoEnVivo> buscarPorPartido(PartidoId partidoId);

    /**
     * Elimina el resultado en vivo (p.ej. tras cerrar el partido y
     * publicar el resultado oficial).
     *
     * @param partidoId identificador del partido.
     */
    void eliminar(PartidoId partidoId);
}
