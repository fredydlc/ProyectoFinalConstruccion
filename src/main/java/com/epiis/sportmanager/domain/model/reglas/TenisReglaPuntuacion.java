package com.epiis.sportmanager.domain.model.reglas;

import com.epiis.sportmanager.domain.exceptions.ReglaPuntuacionVioladaException;
import com.epiis.sportmanager.domain.model.aggregates.Resultado;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.Puntos;

/**
 * Regla de puntuacion simplificada para tenis: 1 punto al ganador y
 * 0 al perdedor (no se admiten empates).
 *
 * <p>Se usa como disciplina incorporable en runtime via
 * {@code POST /api/disciplinas} (TC-02 del Cap. III). No se registra en
 * el constructor de {@link ReglaPuntuacionFactory}: la fabrica solo
 * conoce FUTBOL y VOLEIBOL, y TENIS se anade por reflexion sin tocar a
 * los consumidores (OCP + LSP).</p>
 */
public final class TenisReglaPuntuacion implements ReglaPuntuacion {

    private static final int PUNTOS_VICTORIA = 1;
    private static final int PUNTOS_DERROTA = 0;

    public TenisReglaPuntuacion() {
    }

    @Override
    public Deporte deporte() {
        return Deporte.TENIS;
    }

    @Override
    public Puntos calcular(Resultado resultado) {
        if (!validar(resultado)) {
            throw new ReglaPuntuacionVioladaException(
                Deporte.TENIS,
                "marcador invalido para tenis: " + resultado.marcador());
        }
        return resultado.marcador().ganaLocal()
            ? Puntos.de(PUNTOS_VICTORIA, PUNTOS_DERROTA)
            : Puntos.de(PUNTOS_DERROTA, PUNTOS_VICTORIA);
    }

    @Override
    public boolean validar(Resultado resultado) {
        if (resultado == null || resultado.marcador() == null) {
            return false;
        }
        var marcador = resultado.marcador();
        return marcador.golesLocal() >= 0
            && marcador.golesVisitante() >= 0
            && !marcador.empate();
    }
}
