package com.epiis.sportmanager.domain.exceptions;

import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;

/**
 * Se lanza cuando se intenta mutar un {@code ResultadoOficial} ya publicado.
 *
 * <p>Modela la restriccion de negocio critica del caso SportManager:
 * "no modificar resultados oficiales sin autorizacion ni historial".
 * La immutabilidad tras la publicacion es una propiedad estructural
 * del agregado, no una politica procedural; cualquier intento de
 * mutacion posterior se rechaza en tiempo de ejecucion con esta
 * excepcion.</p>
 *
 * <p>Vinculada al control P-04 (Concurrencia en resultados) y al
 * caso de prueba TC-01 del Cap. III.</p>
 */
public class ResultadoOficialInmutableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final ResultadoId resultadoId;

    public ResultadoOficialInmutableException(ResultadoId resultadoId) {
        super("El resultado oficial " + resultadoId + " es inmutable tras su publicacion. "
              + "Toda modificacion requiere un evento compensatorio explicito autorizado.");
        this.resultadoId = resultadoId;
    }

    public ResultadoOficialInmutableException(ResultadoId resultadoId, String operacion) {
        super("Operacion '" + operacion + "' rechazada: el resultado oficial " + resultadoId
              + " es inmutable tras su publicacion.");
        this.resultadoId = resultadoId;
    }

    public ResultadoId resultadoId() {
        return resultadoId;
    }
}
