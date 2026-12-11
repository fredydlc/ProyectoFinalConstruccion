package com.epiis.sportmanager.application.dto;

import com.epiis.sportmanager.domain.model.valueobjects.CorrelationId;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;

import java.util.Objects;

/**
 * Comando de entrada para {@code PublicarMarcadorVivoUseCase}.
 *
 * <p>Solicita la actualizacion del marcador en vivo de un partido en
 * curso. El caso de uso recupera o crea el {@code ResultadoEnVivo},
 * lo actualiza y publica el evento al bus.</p>
 *
 * @param partidoId partido cuyo marcador se actualiza.
 * @param golesLocal anotacion actualizada del local.
 * @param golesVisitante anotacion actualizada del visitante.
 * @param correlationId trazabilidad; si es nulo se genera uno nuevo.
 */
public record PublicarMarcadorVivoCommand(
    PartidoId partidoId,
    int golesLocal,
    int golesVisitante,
    CorrelationId correlationId
) {
    public PublicarMarcadorVivoCommand {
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

    public static PublicarMarcadorVivoCommand de(PartidoId partidoId,
                                                  int golesLocal,
                                                  int golesVisitante) {
        return new PublicarMarcadorVivoCommand(
            partidoId, golesLocal, golesVisitante, CorrelationId.generar());
    }

    public com.epiis.sportmanager.domain.model.valueobjects.Marcador marcador() {
        return com.epiis.sportmanager.domain.model.valueobjects.Marcador.de(
            golesLocal, golesVisitante);
    }
}
