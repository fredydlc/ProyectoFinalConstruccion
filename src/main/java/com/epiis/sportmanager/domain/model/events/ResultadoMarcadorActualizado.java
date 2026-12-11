package com.epiis.sportmanager.domain.model.events;

import com.epiis.sportmanager.domain.model.valueobjects.CorrelationId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;

import java.time.Instant;
import java.util.Objects;

/**
 * Evento de dominio emitido cuando un {@code ResultadoEnVivo} actualiza
 * su marcador durante el transcurso de un partido.
 *
 * <p>Postcondicion del contrato {@code Resultado.publicar(...)}: el
 * estado del resultado es observable y trazable. A diferencia de
 * {@link ResultadoOficialPublicado}, este evento es revocable: el
 * resultado en vivo puede actualizarse o revocarse sin necesidad de
 * evento compensatorio, porque su ciclo de vida esta acotado al
 * partido.</p>
 *
 * <p>Vinculado al caso de prueba TC-03 del Cap. III: publicacion en
 * vivo sobrevive a fallo transitorio del bus de eventos.</p>
 */
public final class ResultadoMarcadorActualizado implements EventoDominio {

    private final ResultadoId resultadoId;
    private final PartidoId partidoId;
    private final Marcador marcador;
    private final Deporte deporte;
    private final CorrelationId correlationId;
    private final Instant ocurridoEn;

    public ResultadoMarcadorActualizado(ResultadoId resultadoId,
                                         PartidoId partidoId,
                                         Marcador marcador,
                                         Deporte deporte,
                                         CorrelationId correlationId) {
        this.resultadoId = Objects.requireNonNull(resultadoId, "resultadoId");
        this.partidoId = Objects.requireNonNull(partidoId, "partidoId");
        this.marcador = Objects.requireNonNull(marcador, "marcador");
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
        return "ResultadoMarcadorActualizado";
    }

    public ResultadoId resultadoId() {
        return resultadoId;
    }

    public PartidoId partidoId() {
        return partidoId;
    }

    public Marcador marcador() {
        return marcador;
    }

    public Deporte deporte() {
        return deporte;
    }

    @Override
    public String toString() {
        return "ResultadoMarcadorActualizado{resultadoId=" + resultadoId
            + ", partidoId=" + partidoId
            + ", marcador=" + marcador
            + ", deporte=" + deporte
            + ", correlationId=" + correlationId
            + ", ocurridoEn=" + ocurridoEn + '}';
    }
}
