package com.epiis.sportmanager.domain.model.valueobjects;

/**
 * Puntos otorgados a los equipos de un partido para la tabla de posiciones.
 *
 * <p>Value Object inmutable. Postcondicion del contrato
 * {@code ReglaPuntuacion.calcular(...)} definido en el Cap. II del
 * informe: ninguno de los valores puede ser negativo ni nulo. La
 * validacion se ejecuta en el constructor compacto.</p>
 *
 * <p>Se diferencia de {@link Marcador} porque representa el puntaje
 * acumulado en la tabla de posiciones (no la anotacion del partido).</p>
 */
public record Puntos(int local, int visitante) {

    public Puntos {
        if (local < 0 || visitante < 0) {
            throw new IllegalArgumentException(
                "Puntos no pueden ser negativos: local=" + local + ", visitante=" + visitante);
        }
    }

    public static Puntos victoriaLocal() {
        return new Puntos(3, 0);
    }

    public static Puntos victoriaVisitante() {
        return new Puntos(0, 3);
    }

    public static Puntos empate() {
        return new Puntos(1, 1);
    }

    public static Puntos de(int local, int visitante) {
        return new Puntos(local, visitante);
    }

    public int total() {
        return local + visitante;
    }
}
