package com.epiis.sportmanager.domain.model.aggregates;

import com.epiis.sportmanager.domain.exceptions.ResultadoOficialInmutableException;
import com.epiis.sportmanager.domain.exceptions.ResultadoYaPublicadoException;
import com.epiis.sportmanager.domain.model.events.ResultadoOficialPublicado;
import com.epiis.sportmanager.domain.model.valueobjects.CorrelationId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;
import com.epiis.sportmanager.domain.model.valueobjects.Version;

import java.util.Objects;

/**
 * Resultado oficial: inmutable tras su publicacion.
 *
 * <p>Aplicacion de LSP (Cap. II §2.1 Aplicacion 2) y cumplimiento de
 * la restriccion de negocio critica del caso SportManager: "no
 * modificar resultados oficiales sin autorizacion ni historial". La
 * immutabilidad es una propiedad estructural del agregado, no una
 * politica procedural.</p>
 *
 * <p>El resultado oficial se crea mediante el metodo factoria
 * {@link #publicar(PartidoId, Deporte, Marcador, CorrelationId)} que
 * lo deja en estado publicado e irreversible desde el primer momento,
 * emitiendo el evento {@link ResultadoOficialPublicado}. Cualquier
 * intento posterior de mutacion lanza
 * {@link ResultadoOficialInmutableException}.</p>
 *
 * <p>Vinculado al caso de prueba TC-01 del Cap. III: "Se crea
 * ResultadoOficial inmutable; se emite evento ResultadoOficialPublicado;
 * ninguna invocacion posterior puede modificar el estado; el evento
 * queda en log append-only con correlation ID".</p>
 */
public final class ResultadoOficial extends Resultado {

    private final Marcador marcadorFinal;
    private final boolean publicado;

    private ResultadoOficial(ResultadoId id, PartidoId partidoId, Deporte deporte,
                              Marcador marcadorFinal, Version version, boolean publicado) {
        super(id, partidoId, deporte, version);
        this.marcadorFinal = Objects.requireNonNull(marcadorFinal, "marcadorFinal");
        this.publicado = publicado;
    }

    /**
     * Crea un resultado oficial ya publicado e inmutable, emitiendo
     * el evento {@link ResultadoOficialPublicado}.
     *
     * <p>Es el unico punto del sistema que produce un resultado
     * oficial: el caso de uso {@code RegistrarResultadoOficial} lo
     * invoca tras recibir el marcador validado por el arbitro.</p>
     *
     * @param partidoId partido al que corresponde el resultado.
     * @param deporte disciplina del partido.
     * @param marcadorFinal marcador cerrado y validado.
     * @param correlationId identificador de correlacion para trazabilidad.
     * @return nueva instancia inmutable y publicada.
     */
    public static ResultadoOficial publicar(PartidoId partidoId,
                                              Deporte deporte,
                                              Marcador marcadorFinal,
                                              CorrelationId correlationId) {
        Objects.requireNonNull(partidoId, "partidoId");
        Objects.requireNonNull(deporte, "deporte");
        Objects.requireNonNull(marcadorFinal, "marcadorFinal");
        Objects.requireNonNull(correlationId, "correlationId");
        ResultadoId id = ResultadoId.generar();
        ResultadoOficial resultado = new ResultadoOficial(
            id, partidoId, deporte, marcadorFinal, Version.inicial(), true);
        resultado.registrarEvento(new ResultadoOficialPublicado(
            id, partidoId, marcadorFinal, deporte, correlationId));
        return resultado;
    }

    /**
     * Reconstruye un resultado oficial desde el repositorio
     * append-only, sin emitir un nuevo evento.
     *
     * <p>Lo invoca el adaptador de persistencia al hidratar el
     * agregado desde la base de eventos. No incrementa la version:
     * la version se recupera del almacenamiento.</p>
     *
     * @param id identificador persistido.
     * @param partidoId partido asociado.
     * @param deporte disciplina.
     * @param marcadorFinal marcador cerrado.
     * @param version version persistida.
     * @return instancia hidratada sin eventos pendientes.
     */
    public static ResultadoOficial reconstruir(ResultadoId id,
                                                 PartidoId partidoId,
                                                 Deporte deporte,
                                                 Marcador marcadorFinal,
                                                 Version version) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(partidoId, "partidoId");
        Objects.requireNonNull(deporte, "deporte");
        Objects.requireNonNull(marcadorFinal, "marcadorFinal");
        Objects.requireNonNull(version, "version");
        return new ResultadoOficial(id, partidoId, deporte, marcadorFinal, version, true);
    }

    /**
     * Intento de republicacion: lanza
     * {@link ResultadoYaPublicadoException} porque un resultado
     * oficial es univoco e irreversible.
     */
    @Override
    public void publicar(CorrelationId correlationId) {
        Objects.requireNonNull(correlationId, "correlationId");
        throw new ResultadoYaPublicadoException(id());
    }

    /**
     * Intento de mutacion: lanza
     * {@link ResultadoOficialInmutableException}.
     */
    public void actualizarMarcador(Marcador nuevoMarcador, CorrelationId correlationId) {
        throw new ResultadoOficialInmutableException(id(), "actualizarMarcador");
    }

    @Override
    public Marcador marcador() {
        return marcadorFinal;
    }

    @Override
    public boolean publicado() {
        return publicado;
    }
}
