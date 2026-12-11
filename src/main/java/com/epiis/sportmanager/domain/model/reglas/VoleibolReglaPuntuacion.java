package com.epiis.sportmanager.domain.model.reglas;

import com.epiis.sportmanager.domain.exceptions.ReglaPuntuacionVioladaException;
import com.epiis.sportmanager.domain.model.aggregates.Resultado;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.Puntos;

/**
 * Regla de puntuacion para voleibol: 3 puntos al ganador si gana 3-0
 * o 3-1; 2 puntos al ganador y 1 al perdedor si gana 3-2.
 *
 * <p>Implementacion concreta de {@link ReglaPuntuacion} para la
 * disciplina {@link Deporte#VOLEIBOL}. Ilustra como el patron Strategy
 * permite modelar reglas cuya estructura difiere de la de futbol:
 * aqui la distribucion de puntos depende del numero de sets
 * disputados, no solo del resultado binario victoria/empate.</p>
 *
 * <p>Invariante deportiva: el marcador de voleibol se interpreta como
 * sets ganados por cada equipo. Un equipo debe alcanzar 3 sets para
 * ganar; el perdedor puede tener 0, 1 o 2 sets. La validacion
 * rechaza marcadores inconsistentes (p.ej. 4-4, 3-3, 2-0).</p>
 */
public final class VoleibolReglaPuntuacion implements ReglaPuntuacion {

    private static final int PUNTOS_VICTORIA_3_0_O_3_1 = 3;
    private static final int PUNTOS_VICTORIA_3_2 = 2;
    private static final int PUNTOS_DERROTA_3_2 = 1;
    private static final int PUNTOS_DERROTA_3_0_O_3_1 = 0;
    private static final int SETS_PARA_GANAR = 3;

    @Override
    public Deporte deporte() {
        return Deporte.VOLEIBOL;
    }

    @Override
    public Puntos calcular(Resultado resultado) {
        if (!validar(resultado)) {
            throw new ReglaPuntuacionVioladaException(
                Deporte.VOLEIBOL,
                "marcador invalido para voleibol: " + resultado.marcador());
        }
        var marcador = resultado.marcador();
        int setsLocal = marcador.golesLocal();
        int setsVisitante = marcador.golesVisitante();
        boolean ganaLocal = setsLocal > setsVisitante;
        int setsPerdedor = Math.min(setsLocal, setsVisitante);

        if (ganaLocal) {
            return setsPerdedor <= 1
                ? Puntos.de(PUNTOS_VICTORIA_3_0_O_3_1, PUNTOS_DERROTA_3_0_O_3_1)
                : Puntos.de(PUNTOS_VICTORIA_3_2, PUNTOS_DERROTA_3_2);
        }
        return setsPerdedor <= 1
            ? Puntos.de(PUNTOS_DERROTA_3_0_O_3_1, PUNTOS_VICTORIA_3_0_O_3_1)
            : Puntos.de(PUNTOS_DERROTA_3_2, PUNTOS_VICTORIA_3_2);
    }

    @Override
    public boolean validar(Resultado resultado) {
        if (resultado == null) {
            return false;
        }
        var marcador = resultado.marcador();
        if (marcador == null) {
            return false;
        }
        int setsLocal = marcador.golesLocal();
        int setsVisitante = marcador.golesVisitante();
        if (setsLocal < 0 || setsVisitante < 0) {
            return false;
        }
        if (setsLocal == setsVisitante) {
            return false;
        }
        int ganador = Math.max(setsLocal, setsVisitante);
        int perdedor = Math.min(setsLocal, setsVisitante);
        if (ganador != SETS_PARA_GANAR) {
            return false;
        }
        return perdedor <= 2;
    }
}
