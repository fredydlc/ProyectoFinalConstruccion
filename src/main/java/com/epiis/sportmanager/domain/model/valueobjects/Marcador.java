package com.epiis.sportmanager.domain.model.valueobjects;

import java.util.Objects;

/**
 * Marcador de un partido: anotacion del equipo local y del equipo visitante.
 *
 * <p>Value Object inmutable. Los valores son no negativos; la validacion
 * se ejecuta en el constructor compacto y lanza
 * {@link com.epiis.sportmanager.domain.exceptions.MarcadorInvalidoException}
 * para preservar las invariantes del dominio deportivo.</p>
 *
 * <p>La distincion entre {@code Marcador} (anotacion del partido, p.ej. 2-1
 * en futbol, 3-2 en sets de voleibol) y {@link Puntos} (puntos otorgados
 * a cada equipo para la tabla de posiciones, p.ej. 3-0 por victoria)
 * es deliberada y forma parte del modelo del dominio.</p>
 */
public record Marcador(int golesLocal, int golesVisitante) {

    public Marcador {
        if (golesLocal < 0 || golesVisitante < 0) {
            throw new com.epiis.sportmanager.domain.exceptions.MarcadorInvalidoException(
                golesLocal, golesVisitante);
        }
    }

    public static Marcador de(int local, int visitante) {
        return new Marcador(local, visitante);
    }

    public boolean empate() {
        return golesLocal == golesVisitante;
    }

    public boolean ganaLocal() {
        return golesLocal > golesVisitante;
    }

    public boolean ganaVisitante() {
        return golesVisitante > golesLocal;
    }

    public Marcador invertir() {
        return new Marcador(golesVisitante, golesLocal);
    }
}
