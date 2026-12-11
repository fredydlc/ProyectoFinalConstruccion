package com.epiis.sportmanager.application.dto;

import com.epiis.sportmanager.domain.model.valueobjects.EquipoId;

import java.util.Objects;

/**
 * DTO de una fila de la tabla de posiciones.
 *
 * <p>Expone los campos relevantes para la clasificacion deportiva:
 * partidos jugados, ganados, empatados, perdidos, puntos a favor, en
 * contra, diferencia y puntos acumulados.</p>
 */
public record PosicionDTO(
    EquipoId equipoId,
    String nombreEquipo,
    int partidosJugados,
    int partidosGanados,
    int partidosEmpatados,
    int partidosPerdidos,
    int puntosAFavor,
    int puntosEnContra,
    int diferenciaPuntos,
    int puntosTabla
) {
    public PosicionDTO {
        Objects.requireNonNull(equipoId, "equipoId");
        if (nombreEquipo == null || nombreEquipo.isBlank()) {
            throw new IllegalArgumentException("nombreEquipo no puede ser vacio");
        }
    }
}
