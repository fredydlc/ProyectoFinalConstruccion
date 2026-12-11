package com.epiis.sportmanager.domain.exceptions;

import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;

/**
 * Se lanza cuando se solicita un resultado por identificador y no se
 * encuentra en el repositorio.
 *
 * <p>Diseñada para distinguirse de las excepciones de infraestructura
 * (p.ej. SQLNonTransientException) en el manejo global de errores:
 * esta excepcion se mapea a HTTP 404 en el adaptador REST, mientras
 * que las de infraestructura se mapean a 5xx.</p>
 */
public class ResultadoNoEncontradoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final ResultadoId resultadoId;

    public ResultadoNoEncontradoException(ResultadoId resultadoId) {
        super("Resultado no encontrado: " + resultadoId);
        this.resultadoId = resultadoId;
    }

    public ResultadoId resultadoId() {
        return resultadoId;
    }
}
