package com.epiis.sportmanager.domain.model.aggregates;

import com.epiis.sportmanager.domain.model.valueobjects.CategoriaId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.EquipoId;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;

import java.time.Instant;
import java.util.Objects;

/**
 * Agregado {@code Partido}: encuentro entre dos equipos dentro de
 * una categoria.
 *
 * <p>El partido es el contexto en el que se registran los marcadores
 * que dan lugar a los resultados en vivo y oficiales. No contiene
 * logica de puntuacion: esa responsabilidad vive en el contrato
 * {@link com.epiis.sportmanager.domain.model.reglas.ReglaPuntuacion}
 * y se invoca desde el caso de uso.</p>
 *
 * <p>Invariante deportiva: los dos equipos del partido son distintos
 * y pertenecen a la misma categoria. El estado del partido se
 * describe como PROGRAMADO, EN_CURSO, FINALIZADO o SUSPENDIDO.</p>
 */
public final class Partido {

    public enum Estado {
        PROGRAMADO,
        EN_CURSO,
        FINALIZADO,
        SUSPENDIDO
    }

    private final PartidoId id;
    private final EquipoId equipoLocal;
    private final EquipoId equipoVisitante;
    private final CategoriaId categoriaId;
    private final Deporte deporte;
    private final Instant programadoPara;
    private Estado estado;
    private Marcador marcadorActual;

    public Partido(PartidoId id,
                   EquipoId equipoLocal,
                   EquipoId equipoVisitante,
                   CategoriaId categoriaId,
                   Deporte deporte,
                   Instant programadoPara) {
        this.id = Objects.requireNonNull(id, "id");
        this.equipoLocal = Objects.requireNonNull(equipoLocal, "equipoLocal");
        this.equipoVisitante = Objects.requireNonNull(equipoVisitante, "equipoVisitante");
        this.categoriaId = Objects.requireNonNull(categoriaId, "categoriaId");
        this.deporte = Objects.requireNonNull(deporte, "deporte");
        this.programadoPara = Objects.requireNonNull(programadoPara, "programadoPara");
        if (equipoLocal.equals(equipoVisitante)) {
            throw new IllegalArgumentException(
                "El equipo local y visitante no pueden ser el mismo: " + equipoLocal);
        }
        this.estado = Estado.PROGRAMADO;
        this.marcadorActual = Marcador.de(0, 0);
    }

    public void iniciar() {
        if (estado != Estado.PROGRAMADO) {
            throw new IllegalStateException(
                "No se puede iniciar un partido en estado " + estado);
        }
        this.estado = Estado.EN_CURSO;
    }

    public void actualizarMarcador(Marcador nuevoMarcador) {
        if (estado != Estado.EN_CURSO) {
            throw new IllegalStateException(
                "No se puede actualizar el marcador de un partido en estado " + estado);
        }
        this.marcadorActual = Objects.requireNonNull(nuevoMarcador, "nuevoMarcador");
    }

    public Marcador finalizar() {
        if (estado != Estado.EN_CURSO) {
            throw new IllegalStateException(
                "No se puede finalizar un partido en estado " + estado);
        }
        this.estado = Estado.FINALIZADO;
        return marcadorActual;
    }

    public void suspender() {
        if (estado == Estado.FINALIZADO) {
            throw new IllegalStateException(
                "No se puede suspender un partido ya finalizado");
        }
        this.estado = Estado.SUSPENDIDO;
    }

    public PartidoId id() {
        return id;
    }

    public EquipoId equipoLocal() {
        return equipoLocal;
    }

    public EquipoId equipoVisitante() {
        return equipoVisitante;
    }

    public CategoriaId categoriaId() {
        return categoriaId;
    }

    public Deporte deporte() {
        return deporte;
    }

    public Instant programadoPara() {
        return programadoPara;
    }

    public Estado estado() {
        return estado;
    }

    public Marcador marcadorActual() {
        return marcadorActual;
    }

    public boolean esLocal(EquipoId equipoId) {
        return equipoLocal.equals(equipoId);
    }
}
