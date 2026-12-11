package com.epiis.sportmanager.application.ports.out;

import com.epiis.sportmanager.domain.model.aggregates.ResultadoOficial;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;

import java.util.Optional;

/**
 * Puerto de salida: repositorio del agregado {@link ResultadoOficial}.
 *
 * <p>Define el contrato que la capa de infraestructura (FASE 3) implementara
 * sobre PostgreSQL con esquema append-only y eventos de dominio versionados.
 * El adaptador JPA persistira el agregado y sus eventos en la misma
 * transaccion ACID (patron Outbox) para garantizar entrega al menos una vez
 * sin doble publicacion (control P-04 de la Tabla 5 del Cap. III).</p>
 *
 * <p>El bloqueo optimista se materializa en el adaptador: si la version
 * esperada no coincide con la persistida, se lanza
 * {@code OptimisticLockingFailureException} de Spring, que el manejador
 * global de errores mapea a HTTP 409 Conflict.</p>
 *
 * <p>Este puerto vive en la capa de aplicacion para que los casos de uso
 * lo consuman; la implementacion vive en infraestructura y nunca es
 * referenciada por la aplicacion ni por el dominio (regla de dependencia
 * del Cap. II).</p>
 */
public interface RepositorioResultados {

    /**
     * Persiste un resultado oficial recien publicado.
     *
     * <p>La implementacion debe:</p>
     * <ol>
     *   <li>Persistir el agregado con su version inicial.</li>
     *   <li>Persistir los eventos de dominio pendientes en una tabla
     *       Outbox, en la misma transaccion ACID.</li>
     *   <li>Confirmar la transaccion.</li>
     * </ol>
     *
     * <p>La publicacion asincrona al bus de eventos la realiza el
     * procesador Outbox, no este metodo.</p>
     *
     * @param resultado agregado a persistir.
     */
    void guardar(ResultadoOficial resultado);

    /**
     * Busca un resultado oficial por su identificador unico.
     *
     * @param id identificador del resultado.
     * @return el resultado si existe; {@code Optional.empty()} si no.
     */
    Optional<ResultadoOficial> buscarPorId(ResultadoId id);

    /**
     * Busca el resultado oficial asociado a un partido.
     *
     * @param partidoId identificador del partido.
     * @return el resultado oficial si el partido ya fue cerrado;
     *         {@code Optional.empty()} si aun no tiene resultado oficial.
     */
    Optional<ResultadoOficial> buscarPorPartido(PartidoId partidoId);

    /**
     * Verifica si un partido ya tiene resultado oficial publicado.
     *
     * <p>Util para que el caso de uso {@code RegistrarResultadoOficial}
     * rechace duplicados antes de intentar persistir.</p>
     *
     * @param partidoId identificador del partido.
     * @return {@code true} si ya existe resultado oficial para el partido.
     */
    boolean existeParaPartido(PartidoId partidoId);
}
