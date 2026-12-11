package com.epiis.sportmanager.domain.model.reglas;

import com.epiis.sportmanager.domain.exceptions.ReglaPuntuacionVioladaException;
import com.epiis.sportmanager.domain.model.aggregates.Resultado;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.Puntos;

/**
 * Regla de puntuacion para futbol: 3 puntos al ganador, 1 a cada
 * equipo en caso de empate, 0 al perdedor.
 *
 * <p>Implementacion concreta de {@link ReglaPuntuacion} para la
 * disciplina {@link Deporte#FUTBOL}. Sustituye a la sentencia
 * switch-case hardcodeada identificada como causa raiz de P-01 en
 * la Tabla 1 del Cap. I.</p>
 *
 * <p>Invariante deportiva: un marcador de futbol no puede declarar
 * sets (no aplica); la validacion se limita a confirmar que el
 * marcador existe y sus valores son coherentes con la disciplina.</p>
 */
public final class FutbolReglaPuntuacion implements ReglaPuntuacion {

    private static final int PUNTOS_VICTORIA = 3;
    private static final int PUNTOS_EMPATE = 1;
    private static final int PUNTOS_DERROTA = 0;

    @Override
    public Deporte deporte() {
        return Deporte.FUTBOL;
    }

    @Override
    public Puntos calcular(Resultado resultado) {
        if (!validar(resultado)) {
            throw new ReglaPuntuacionVioladaException(
                Deporte.FUTBOL,
                "marcador invalido para futbol: " + resultado.marcador());
        }
        var marcador = resultado.marcador();
        if (marcador.empate()) {
            return Puntos.empate();
        }
        return marcador.ganaLocal()
            ? Puntos.de(PUNTOS_VICTORIA, PUNTOS_DERROTA)
            : Puntos.de(PUNTOS_DERROTA, PUNTOS_VICTORIA);
    }

    @Override
    public boolean validar(Resultado resultado) {
        if (resultado == null) {
            return false;
        }
        var marcador = resultado.marcador();
        return marcador != null
            && marcador.golesLocal() >= 0
            && marcador.golesVisitante() >= 0;
    }
}
