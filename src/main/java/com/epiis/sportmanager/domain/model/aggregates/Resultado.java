package com.epiis.sportmanager.domain.model.aggregates;

import com.epiis.sportmanager.domain.model.events.EventoDominio;
import com.epiis.sportmanager.domain.model.events.ResultadoMarcadorActualizado;
import com.epiis.sportmanager.domain.model.events.ResultadoOficialPublicado;
import com.epiis.sportmanager.domain.model.events.ResultadoRevocado;
import com.epiis.sportmanager.domain.model.valueobjects.CorrelationId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;
import com.epiis.sportmanager.domain.model.valueobjects.Version;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Agregado raiz {@code Resultado}.
 *
 * <p>Aplicacion del principio LSP del Cap. II: el supertype
 * {@code Resultado} declara el contrato comun a ambos subtipos
 * (identidad, partido, deporte, marcador, eventos emitidos, version
 * para bloqueo optimista). Los subtipos {@link ResultadoEnVivo} y
 * {@link ResultadoOficial} satisfacen el contrato con semantica
 * diferenciada:</p>
 *
 * <ul>
 *   <li>{@link ResultadoEnVivo}: mutable, ciclo de vida acotado al
 *       partido, publicable y revocable. Emite eventos
 *       {@link ResultadoMarcadorActualizado} y {@link ResultadoRevocado}.</li>
 *   <li>{@link ResultadoOficial}: inmutable tras su publicacion, con
 *       historial de eventos append-only. Emite un unico evento
 *       {@link ResultadoOficialPublicado} irreversibile sin evento
 *       compensatorio explicito.</li>
 * </ul>
 *
 * <p>La clase esta sellada ({@code sealed}) con {@code permits}
 * explicito: el compilador garantiza que solo los subtipos
 * declarados pueden extenderla, haciendo verificable el cumplimiento
 * de LSP.</p>
 *
 * <p>Postcondicion del contrato {@code publicar(...)}: el estado
 * posterior del resultado es observable y trazable. Ambos subtipos
 * lo cumplen emitiendo eventos de dominio con correlation ID.</p>
 */
public abstract sealed class Resultado
    permits ResultadoEnVivo, ResultadoOficial {

    private final ResultadoId id;
    private final PartidoId partidoId;
    private final Deporte deporte;
    private final List<EventoDominio> eventos;
    private Version version;

    protected Resultado(ResultadoId id, PartidoId partidoId, Deporte deporte, Version version) {
        this.id = Objects.requireNonNull(id, "id");
        this.partidoId = Objects.requireNonNull(partidoId, "partidoId");
        this.deporte = Objects.requireNonNull(deporte, "deporte");
        this.version = Objects.requireNonNull(version, "version");
        this.eventos = new ArrayList<>();
    }

    public ResultadoId id() {
        return id;
    }

    public PartidoId partidoId() {
        return partidoId;
    }

    public Deporte deporte() {
        return deporte;
    }

    public Version version() {
        return version;
    }

    public abstract Marcador marcador();

    public abstract boolean publicado();

    /**
     * Publica el resultado conforme al contrato del supertype.
     *
     * <p>Postcondicion: el estado del resultado es observable y
     * trazable. Cada subtype implementa la operacion con semantica
     * propia.</p>
     *
     * @param correlationId identificador de correlacion para trazabilidad.
     */
    public abstract void publicar(CorrelationId correlationId);

    /**
     * Lista inmutable de eventos de dominio emitidos por el agregado.
     *
     * <p>Los eventos se acumulan internamente hasta que el caso de uso
     * los publica al bus de eventos mediante el patron Outbox.</p>
     */
    public List<EventoDominio> eventos() {
        return Collections.unmodifiableList(eventos);
    }

    /**
     * Extrae y limpia los eventos emitidos para su publicacion al bus.
     *
     * <p>Tras invocar este metodo, el agregado queda sin eventos
     * pendientes. Lo invoca el caso de uso despues de persistir el
     * agregado en el repositorio append-only.</p>
     */
    public List<EventoDominio> extraerEventos() {
        List<EventoDominio> pendientes = new ArrayList<>(eventos);
        eventos.clear();
        return pendientes;
    }

    protected void registrarEvento(EventoDominio evento) {
        Objects.requireNonNull(evento, "evento");
        eventos.add(evento);
    }

    protected void incrementarVersion() {
        this.version = version.siguiente();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Resultado otro)) return false;
        return id.equals(otro.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id
            + ", partidoId=" + partidoId
            + ", deporte=" + deporte
            + ", marcador=" + marcador()
            + ", publicado=" + publicado()
            + ", version=" + version + '}';
    }
}
