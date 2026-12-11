package com.epiis.sportmanager.application.dto;

import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;
import com.epiis.sportmanager.domain.model.valueobjects.Version;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * DTO de salida del caso de uso {@code RegistrarResultadoOficial}.
 *
 * <p>Expone al adaptador primario (REST Controller) el estado del
 * resultado oficial publicado: identificador, partido, marcador,
 * deporte, version y eventos emitidos para trazabilidad.</p>
 *
 * <p>El {@code publicadoEn} registra el instante en que el agregado
 * emitio el evento {@code ResultadoOficialPublicado}; se extrae del
 * primer evento de la lista.</p>
 */
public record ResultadoOficialDTO(
    ResultadoId id,
    PartidoId partidoId,
    int golesLocal,
    int golesVisitante,
    Deporte deporte,
    boolean publicado,
    Version version,
    Instant publicadoEn,
    List<String> eventosEmitidos
) {
    public ResultadoOficialDTO {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(partidoId, "partidoId");
        Objects.requireNonNull(deporte, "deporte");
        Objects.requireNonNull(version, "version");
        eventosEmitidos = eventosEmitidos == null
            ? List.of()
            : List.copyOf(eventosEmitidos);
    }
}
