package com.epiis.sportmanager.domain.model.aggregates;

import com.epiis.sportmanager.domain.exceptions.ResultadoYaPublicadoException;
import com.epiis.sportmanager.domain.model.events.ResultadoMarcadorActualizado;
import com.epiis.sportmanager.domain.model.events.ResultadoRevocado;
import com.epiis.sportmanager.domain.model.valueobjects.CorrelationId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;
import com.epiis.sportmanager.domain.model.valueobjects.Version;

import java.util.Objects;

/**
 * Resultado en vivo: mutable durante el transcurso del partido.
 *
 * <p>Cumplimiento de LSP (Cap. II §2.1 Aplicacion 2): satisface el
 * contrato del supertype {@link Resultado} emitiendo eventos
 * {@link ResultadoMarcadorActualizado} y {@link ResultadoRevocado}
 * con correlation ID, lo que hace observable y trazable el estado.</p>
 *
 * <p>Diferencia clave con {@link ResultadoOficial}: el resultado en
 * vivo puede revocarse directamente; su ciclo de vida esta acotado al
 * partido y no requiere evento compensatorio. La transicion a
 * ResultadoOficial se realiza mediante el caso de uso
 * {@code RegistrarResultadoOficial} en la capa de aplicacion.</p>
 *
 * <p>Vinculado al caso de prueba TC-03 del Cap. III: la publicacion
 * en vivo debe sobrevivir a fallos transitorios del bus de eventos.</p>
 */
public final class ResultadoEnVivo extends Resultado {

    private Marcador marcador;
    private boolean publicado;
    private boolean revocado;

    private ResultadoEnVivo(ResultadoId id, PartidoId partidoId, Deporte deporte,
                            Marcador marcadorInicial, Version version) {
        super(id, partidoId, deporte, version);
        this.marcador = Objects.requireNonNull(marcadorInicial, "marcadorInicial");
        this.publicado = false;
        this.revocado = false;
    }

    /**
     * Crea un resultado en vivo inicial con marcador 0-0.
     *
     * @param partidoId identificador del partido asociado.
     * @param deporte disciplina del partido.
     * @return nueva instancia no publicada.
     */
    public static ResultadoEnVivo crear(PartidoId partidoId, Deporte deporte) {
        return new ResultadoEnVivo(
            ResultadoId.generar(),
            partidoId,
            deporte,
            Marcador.de(0, 0),
            Version.inicial());
    }

    /**
     * Crea un resultado en vivo con marcador inicial explícito.
     *
     * @param partidoId identificador del partido.
     * @param deporte disciplina del partido.
     * @param marcadorInicial marcador de arranque.
     * @return nueva instancia no publicada.
     */
    public static ResultadoEnVivo crear(PartidoId partidoId, Deporte deporte, Marcador marcadorInicial) {
        return new ResultadoEnVivo(
            ResultadoId.generar(),
            partidoId,
            deporte,
            marcadorInicial,
            Version.inicial());
    }

    /**
     * Reconstruye un resultado en vivo desde el repositorio, sin emitir
     * eventos. Lo invoca el adaptador de persistencia al hidratar el
     * agregado desde la base de datos.
     *
     * @param id identificador persistido.
     * @param partidoId partido asociado.
     * @param deporte disciplina.
     * @param marcador marcador actual.
     * @param publicado si ya fue publicado al menos una vez.
     * @param revocado si fue revocado.
     * @param version version persistida para bloqueo optimista.
     * @return instancia hidratada sin eventos pendientes.
     */
    public static ResultadoEnVivo reconstruir(ResultadoId id,
                                                PartidoId partidoId,
                                                Deporte deporte,
                                                Marcador marcador,
                                                boolean publicado,
                                                boolean revocado,
                                                Version version) {
        ResultadoEnVivo vivo = new ResultadoEnVivo(id, partidoId, deporte, marcador, version);
        vivo.publicado = publicado;
        vivo.revocado = revocado;
        return vivo;
    }

    /**
     * Actualiza el marcador y emite un evento
     * {@link ResultadoMarcadorActualizado}.
     *
     * <p>No lanza excepcion si el resultado ya fue publicado: el
     * resultado en vivo admite multiples actualizaciones durante el
     * partido. Si el resultado fue revocado, lanza
     * {@link IllegalStateException} porque un resultado revocado no
     * puede seguir actualizandose.</p>
     *
     * @param nuevoMarcador marcador actualizado.
     * @param correlationId identificador de correlacion para trazabilidad.
     */
    public void actualizarMarcador(Marcador nuevoMarcador, CorrelationId correlationId) {
        Objects.requireNonNull(nuevoMarcador, "nuevoMarcador");
        Objects.requireNonNull(correlationId, "correlationId");
        if (revocado) {
            throw new IllegalStateException(
                "No se puede actualizar un resultado en vivo revocado: " + id());
        }
        this.marcador = nuevoMarcador;
        this.publicado = true;
        incrementarVersion();
        registrarEvento(new ResultadoMarcadorActualizado(
            id(), partidoId(), marcador, deporte(), correlationId));
    }

    /**
     * Revoca el resultado en vivo y emite un evento
     * {@link ResultadoRevocado}.
     *
     * <p>La revocacion es definitiva: el resultado no puede
     * actualizarse ni republicarse. Si el resultado ya estaba
     * revocado, lanza {@link IllegalStateException}.</p>
     *
     * @param correlationId identificador de correlacion para trazabilidad.
     */
    public void revocar(CorrelationId correlationId) {
        Objects.requireNonNull(correlationId, "correlationId");
        if (revocado) {
            throw new IllegalStateException(
                "El resultado en vivo ya estaba revocado: " + id());
        }
        this.revocado = true;
        this.publicado = false;
        incrementarVersion();
        registrarEvento(new ResultadoRevocado(id(), partidoId(), deporte(), correlationId));
    }

    /**
     * Publica el resultado en vivo: equivalente a la primera
     * actualizacion del marcador.
     *
     * <p>Satisface el contrato del supertype: el estado posterior es
     * observable y trazable mediante el evento emitido.</p>
     */
    @Override
    public void publicar(CorrelationId correlationId) {
        Objects.requireNonNull(correlationId, "correlationId");
        if (revocado) {
            throw new ResultadoYaPublicadoException(id());
        }
        this.publicado = true;
        incrementarVersion();
        registrarEvento(new ResultadoMarcadorActualizado(
            id(), partidoId(), marcador, deporte(), correlationId));
    }

    @Override
    public Marcador marcador() {
        return marcador;
    }

    @Override
    public boolean publicado() {
        return publicado;
    }

    public boolean revocado() {
        return revocado;
    }
}
