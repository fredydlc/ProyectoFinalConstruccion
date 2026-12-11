package com.epiis.sportmanager.application.dto;

import com.epiis.sportmanager.domain.model.valueobjects.CategoriaId;

import java.util.List;
import java.util.Objects;

/**
 * DTO de salida del caso de uso {@code CalcularTablaPosiciones}.
 *
 * <p>Contiene la lista ordenada de posiciones por clasificacion:
 * puntos descendente, diferencia de puntos descendente, partidos
 * ganados descendente.</p>
 */
public record TablaPosicionesDTO(
    CategoriaId categoriaId,
    List<PosicionDTO> posiciones
) {
    public TablaPosicionesDTO {
        Objects.requireNonNull(categoriaId, "categoriaId");
        posiciones = posiciones == null ? List.of() : List.copyOf(posiciones);
    }
}
