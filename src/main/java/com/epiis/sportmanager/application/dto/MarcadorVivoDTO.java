package com.epiis.sportmanager.application.dto;

import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;

import java.time.Instant;
import java.util.Objects;

/**
 * DTO de salida del caso de uso {@code PublicarMarcadorVivo}.
 *
 * <p>Expone el estado actualizado del marcador en vivo y el instante
 * de la ultima actualizacion para que el portal publico lo muestre.</p>
 */
public record MarcadorVivoDTO(
    PartidoId partidoId,
    int golesLocal,
    int golesVisitante,
    Instant actualizadoEn
) {
    public MarcadorVivoDTO {
        Objects.requireNonNull(partidoId, "partidoId");
        Objects.requireNonNull(actualizadoEn, "actualizadoEn");
    }
}
