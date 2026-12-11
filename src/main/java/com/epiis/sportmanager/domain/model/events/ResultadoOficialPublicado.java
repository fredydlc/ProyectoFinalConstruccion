package com.epiis.sportmanager.domain.model.events;

import com.epiis.sportmanager.domain.model.valueobjects.CorrelationId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;

import java.time.Instant;
import java.util.Objects;

/**
 * Evento de dominio emitido cuando un {@code ResultadoOficial} se
 * publica de forma irreversible.
 *
 * <p>Postcondicion del contrato {@code Resultado.publicar(...)}:
 * el estado del resultado es observable y trazable. Este evento
 * cumple la postcondicion y, ademas, es irreversible sin un evento
 * compensatorio explicito, conforme a la aplicacion de LSP del
 * Cap. II.</p>
 *
 * <p>Vinculado al caso de prueba TC-01 del Cap. III: "Se crea
 * ResultadoOficial inmutable; se emite evento ResultadoOficialPublicado;
 * ninguna invocacion posterior puede modificar el estado".</p>
 */
public final class ResultadoOficialPublicado implements EventoDominio {

    private final ResultadoId resultadoId;
    private final PartidoId partidoId;
    private final Marcador marcadorFinal;
    private final Deporte deporte;
    private final CorrelationId correlationId;
    private final Instant ocurridoEn;

    public ResultadoOficialPublicado(ResultadoId resultadoId,
                                      PartidoId partidoId,
                                      Marcador marcadorFinal,
                                      Deporte deporte,
                                      CorrelationId correlationId) {
        this.resultadoId = Objects.requireNonNull(resultadoId, "resultadoId");
        this.partidoId = Objects.requireNonNull(partidoId, "partidoId");
        this.marcadorFinal = Objects.requireNonNull(marcadorFinal, "marcadorFinal");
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
        return "ResultadoOficialPublicado";
    }

    public ResultadoId resultadoId() {
        return resultadoId;
    }

    public PartidoId partidoId() {
        return partidoId;
    }

    public Marcador marcadorFinal() {
        return marcadorFinal;
    }

    public Deporte deporte() {
        return deporte;
    }

    @Override
    public String toString() {
        return "ResultadoOficialPublicado{resultadoId=" + resultadoId
            + ", partidoId=" + partidoId
            + ", marcadorFinal=" + marcadorFinal
            + ", deporte=" + deporte
            + ", correlationId=" + correlationId
            + ", ocurridoEn=" + ocurridoEn + '}';
    }
}
