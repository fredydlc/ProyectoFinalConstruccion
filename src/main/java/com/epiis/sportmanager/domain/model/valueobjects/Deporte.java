package com.epiis.sportmanager.domain.model.valueobjects;

/**
 * Disciplina deportiva soportada por SportManager.
 *
 * <p>Enum cerrado intencionalmente: en la FASE 1 solo se registran las
 * disciplinas con regla de puntuacion implementada (FUTBOL, VOLEIBOL).
 * La incorporacion de una nueva disciplina (p.ej. TENIS, NATACION)
 * se realiza sin tocar {@code ResultadoService} ni {@code PosicionService}
 * conforme a la aplicacion OCP + DIP del Cap. II; basta con anadir una
 * implementacion de {@code ReglaPuntuacion} y registrarla en
 * {@code ReglaPuntuacionFactory}.</p>
 *
 * <p>El caso de prueba TC-02 del Cap. III simula la incorporacion de
 * TENIS para validar el cumplimiento de LSP.</p>
 */
public enum Deporte {

    FUTBOL,
    VOLEIBOL,
    TENIS;

    public static Deporte parse(String valor) {
        if (valor == null) {
            throw new IllegalArgumentException("Deporte no puede ser nulo");
        }
        try {
            return Deporte.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new com.epiis.sportmanager.domain.exceptions.DeporteNoSoportadoException(valor);
        }
    }
}
