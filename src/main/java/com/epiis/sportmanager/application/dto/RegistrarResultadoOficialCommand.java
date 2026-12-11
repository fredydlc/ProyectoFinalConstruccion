package com.epiis.sportmanager.application.dto;

import com.epiis.sportmanager.domain.model.valueobjects.CorrelationId;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;

import java.util.Objects;

/**
 * Comando de entrada para {@code RegistrarResultadoOficialUseCase}.
 *
 * <p>DTO inmutable (record Java 21). El adaptador primario REST
 * (FASE 3) lo construira a partir del cuerpo JSON de la peticion
 * POST /api/resultados/oficiales.</p>
 *
 * @param partidoId identificador del partido cuyo resultado se publica.
 * @param golesLocal anotacion del equipo local.
 * @param golesVisitante anotacion del equipo visitante.
 * @param correlationId identificador de correlacion para trazabilidad
 *                      E2E; si es nulo, el caso de uso genera uno nuevo.
 */
public record RegistrarResultadoOficialCommand(
    PartidoId partidoId,
    int golesLocal,
    int golesVisitante,
    CorrelationId correlationId
) {
    public RegistrarResultadoOficialCommand {
        Objects.requireNonNull(partidoId, "partidoId");
        if (golesLocal < 0 || golesVisitante < 0) {
            throw new IllegalArgumentException(
                "Anotaciones no pueden ser negativas: local=" + golesLocal
                + ", visitante=" + golesVisitante);
        }
        if (correlationId == null) {
            correlationId = CorrelationId.generar();
        }
    }

    public Marcador marcador() {
        return Marcador.de(golesLocal, golesVisitante);
    }

    public static RegistrarResultadoOficialCommand de(PartidoId partidoId,
                                                       int golesLocal,
                                                       int golesVisitante) {
        return new RegistrarResultadoOficialCommand(
            partidoId, golesLocal, golesVisitante, CorrelationId.generar());
    }
}
