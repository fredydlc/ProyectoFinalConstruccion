package com.epiis.sportmanager.domain.model.events;

import com.epiis.sportmanager.domain.model.valueobjects.CorrelationId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;

import java.time.Instant;
import java.util.Objects;

/**
 * Evento de dominio emitido cuando un {@code ResultadoEnVivo} se
 * revoca (p.ej. por error del arbitro o por anulacion del partido).
 *
 * <p>La revocacion es exclusiva del resultado en vivo; un
 * {@code ResultadoOficial} no puede revocarse directamente, solo
 * mediante un evento compensatorio autorizado explicitamente.</p>
 */
public final class ResultadoRevocado implements EventoDominio {

    private final ResultadoId resultadoId;
    private final PartidoId partidoId;
    private final Deporte deporte;
    private final CorrelationId correlationId;
    private final Instant ocurridoEn;

    public ResultadoRevocado(ResultadoId resultadoId,
                              PartidoId partidoId,
                              Deporte deporte,
                              CorrelationId correlationId) {
        this.resultadoId = Objects.requireNonNull(resultadoId, "resultadoId");
        this.partidoId = Objects.requireNonNull(partidoId, "partidoId");
        this.deporte = Objects.requireNonNull(deporte, "deporte");
        this.correlationId = Objects.requireNonNull(correlationId, "correlationId");
        this.ocurridoEn = Instant.now();
    }

    @Override
    public CorrelationId correlationId() {
        return correlationId;
    }

    @Override
    public Instant ocurridoEn() {
        return ocurridoEn;
    }

    @Override
    public String tipo() {
        return "ResultadoRevocado";
    }

    public ResultadoId resultadoId() {
        return resultadoId;
    }

    public PartidoId partidoId() {
        return partidoId;
    }

    public Deporte deporte() {
        return deporte;
    }

    @Override
    public String toString() {
        return "ResultadoRevocado{resultadoId=" + resultadoId
            + ", partidoId=" + partidoId
            + ", deporte=" + deporte
            + ", correlationId=" + correlationId
            + ", ocurridoEn=" + ocurridoEn + '}';
    }
}
