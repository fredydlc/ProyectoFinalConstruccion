package com.epiis.sportmanager.domain.exceptions;

import com.epiis.sportmanager.domain.model.valueobjects.Deporte;

/**
 * Se lanza cuando se solicita una regla de puntuacion para un deporte
 * no registrado en {@code ReglaPuntuacionFactory}.
 *
 * <p>Permite distinguir en tiempo de ejecucion entre un deporte
 * enumerado pero no implementado (p.ej. NATACION antes de su
 * incorporacion al backlog) y un deporte completamente desconocido.
 * El mensaje incluye el deporte solicitado para diagnosticar la
 * integracion de nuevas disciplinas.</p>
 *
 * <p>Vinculada al caso de prueba TC-02 del Cap. III, que simula la
 * incorporacion de TENIS como disciplina nueva respetando LSP.</p>
 */
public class DeporteNoSoportadoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String deporteSolicitado;

    public DeporteNoSoportadoException(String deporteSolicitado) {
        super("Deporte no soportado por SportManager: '" + deporteSolicitado
              + "'. Registre una implementacion de ReglaPuntuacion en ReglaPuntuacionFactory "
              + "antes de usar esta disciplina.");
        this.deporteSolicitado = deporteSolicitado;
    }

    public DeporteNoSoportadoException(Deporte deporte) {
        super("Deporte " + deporte + " enumerado pero sin implementacion de ReglaPuntuacion "
              + "registrada en ReglaPuntuacionFactory.");
        this.deporteSolicitado = deporte.name();
    }

    public String deporteSolicitado() {
        return deporteSolicitado;
    }
}
