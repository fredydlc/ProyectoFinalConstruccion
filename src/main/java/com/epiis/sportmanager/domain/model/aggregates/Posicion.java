package com.epiis.sportmanager.domain.model.aggregates;

import com.epiis.sportmanager.domain.model.valueobjects.CategoriaId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.EquipoId;
import com.epiis.sportmanager.domain.model.valueobjects.Puntos;
import com.epiis.sportmanager.domain.model.valueobjects.Version;

import java.util.Objects;

/**
 * Agregado raiz {@code Posicion}: fila de la tabla de posiciones de
 * una categoria para un equipo concreto.
 *
 * <p>Aplicacion de la refactorizacion P-03 (Cap. I Tabla 1): el
 * calculo de la tabla de posiciones se unifica contra el contrato
 * {@link com.epiis.sportmanager.domain.model.reglas.ReglaPuntuacion},
 * eliminando la duplicacion de logica entre {@code PosicionService} y
 * {@code ResultadoService} identificada en el AS-IS.</p>
 *
 * <p>Invariantes:</p>
 * <ul>
 *   <li>Los partidos jugados, ganados, empatados y perdidos son no
 *       negativos y coherentes: {@code jugados = ganados + empatados + perdidos}.</li>
 *   <li>Los puntos a favor y en contra son no negativos.</li>
 *   <li>La diferencia de puntos puede ser negativa (en contra) pero
 *       su valor absoluto no excede el total anotado en la categoria.</li>
 * </ul>
 */
public final class Posicion {

    private final EquipoId equipoId;
    private final CategoriaId categoriaId;
    private final Deporte deporte;
    private int partidosJugados;
    private int partidosGanados;
    private int partidosEmpatados;
    private int partidosPerdidos;
    private int puntosAFavor;
    private int puntosEnContra;
    private int puntosTabla;
    private Version version;

    public Posicion(EquipoId equipoId, CategoriaId categoriaId, Deporte deporte) {
        this.equipoId = Objects.requireNonNull(equipoId, "equipoId");
        this.categoriaId = Objects.requireNonNull(categoriaId, "categoriaId");
        this.deporte = Objects.requireNonNull(deporte, "deporte");
        this.partidosJugados = 0;
        this.partidosGanados = 0;
        this.partidosEmpatados = 0;
        this.partidosPerdidos = 0;
        this.puntosAFavor = 0;
        this.puntosEnContra = 0;
        this.puntosTabla = 0;
        this.version = Version.inicial();
    }

    /**
     * Aplica el resultado de un partido a la posicion del equipo.
     *
     * <p>Recibe los {@link Puntos} otorgados por
     * {@link com.epiis.sportmanager.domain.model.reglas.ReglaPuntuacion#calcular(Resultado)}
     * y los integra en la posicion. El equipo puede ser el local o el
     * visitante del resultado; el parametro {@code esLocal} indica el
     * rol del equipo en el partido.</p>
     *
     * <p>Este metodo es el unico punto del sistema donde se actualiza
     * la tabla de posiciones, eliminando la duplicacion de logica
     * identificada en P-03.</p>
     *
     * @param puntos puntos otorgados por la regla de puntuacion.
     * @param anotacionAFavor anotacion del equipo en el partido.
     * @param anotacionEnContra anotacion del rival en el partido.
     * @param esLocal rol del equipo en el partido.
     */
    public void aplicarResultado(Puntos puntos,
                                  int anotacionAFavor,
                                  int anotacionEnContra,
                                  boolean esLocal) {
        Objects.requireNonNull(puntos, "puntos");
        if (anotacionAFavor < 0 || anotacionEnContra < 0) {
            throw new IllegalArgumentException("Anotaciones no pueden ser negativas");
        }
        int puntosEquipo = esLocal ? puntos.local() : puntos.visitante();
        this.partidosJugados++;
        if (anotacionAFavor > anotacionEnContra) {
            this.partidosGanados++;
        } else if (anotacionAFavor < anotacionEnContra) {
            this.partidosPerdidos++;
        } else {
            this.partidosEmpatados++;
        }
        this.puntosAFavor += anotacionAFavor;
        this.puntosEnContra += anotacionEnContra;
        this.puntosTabla += puntosEquipo;
        this.version = version.siguiente();
    }

    public int diferenciaPuntos() {
        return puntosAFavor - puntosEnContra;
    }

    public EquipoId equipoId() {
        return equipoId;
    }

    public CategoriaId categoriaId() {
        return categoriaId;
    }

    public Deporte deporte() {
        return deporte;
    }

    public int partidosJugados() {
        return partidosJugados;
    }

    public int partidosGanados() {
        return partidosGanados;
    }

    public int partidosEmpatados() {
        return partidosEmpatados;
    }

    public int partidosPerdidos() {
        return partidosPerdidos;
    }

    public int puntosAFavor() {
        return puntosAFavor;
    }

    public int puntosEnContra() {
        return puntosEnContra;
    }

    public int puntosTabla() {
        return puntosTabla;
    }

    public Version version() {
        return version;
    }

    /**
     * Reconstruye una posicion desde el repositorio de posiciones.
     */
    public static Posicion reconstruir(EquipoId equipoId,
                                        CategoriaId categoriaId,
                                        Deporte deporte,
                                        int partidosJugados,
                                        int partidosGanados,
                                        int partidosEmpatados,
                                        int partidosPerdidos,
                                        int puntosAFavor,
                                        int puntosEnContra,
                                        int puntosTabla,
                                        Version version) {
        Posicion p = new Posicion(equipoId, categoriaId, deporte);
        p.partidosJugados = partidosJugados;
        p.partidosGanados = partidosGanados;
        p.partidosEmpatados = partidosEmpatados;
        p.partidosPerdidos = partidosPerdidos;
        p.puntosAFavor = puntosAFavor;
        p.puntosEnContra = puntosEnContra;
        p.puntosTabla = puntosTabla;
        p.version = Objects.requireNonNull(version, "version");
        return p;
    }
}
