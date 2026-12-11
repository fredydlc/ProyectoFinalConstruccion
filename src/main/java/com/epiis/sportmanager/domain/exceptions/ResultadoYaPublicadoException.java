package com.epiis.sportmanager.domain.exceptions;

import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;

/**
 * Se lanza cuando se intenta publicar un resultado ya publicado.
 *
 * <p>Diferenciada de {@link ResultadoOficialInmutableException} porque
 * esta se lanza durante el acto de publicacion (precondicion violada:
 * "el resultado no debe estar ya publicado"), mientras que la otra se
 * lanza en mutaciones posteriores.</p>
 *
 * <p>Vinculada al caso de prueba TC-01 del Cap. III, que exige que
 * ninguna invocacion posterior pueda modificar el estado del resultado
 * oficial publicado.</p>
 */
public class ResultadoYaPublicadoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final ResultadoId resultadoId;

    public ResultadoYaPublicadoException(ResultadoId resultadoId) {
        super("El resultado " + resultadoId + " ya fue publicado. "
              + "La publicacion es univoca e irreversible sin evento compensatorio.");
        this.resultadoId = resultadoId;
    }

    public ResultadoId resultadoId() {
        return resultadoId;
    }
}
