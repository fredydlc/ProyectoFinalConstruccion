package com.epiis.sportmanager.domain.exceptions;

import com.epiis.sportmanager.domain.model.valueobjects.Deporte;

/**
 * Se lanza cuando una regla de puntuacion concreta detecta un marcador
 * inconsistente con las reglas del deporte (p.ej. marcador de tenis sin
 * sets ganadores, o marcador de voleibol sin ganador claro).
 *
 * <p>Diferenciada de {@link MarcadorInvalidoException} porque aqui el
 * marcador es sintacticamente valido (no negativo) pero semánticamente
 * incorrecto para la disciplina: por ejemplo, un marcador de futbol
 * "3-2" es valido, pero un marcador de voleibol "3-2" debe validarse
 * contra el sistema de sets.</p>
 */
public class ReglaPuntuacionVioladaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Deporte deporte;

    public ReglaPuntuacionVioladaException(Deporte deporte, String motivo) {
        super("Regla de puntuacion de " + deporte + " violada: " + motivo);
        this.deporte = deporte;
    }

    public Deporte deporte() {
        return deporte;
    }
}
