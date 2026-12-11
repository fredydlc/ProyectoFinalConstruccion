package com.epiis.sportmanager.application.mapper;

import com.epiis.sportmanager.application.dto.PosicionDTO;
import com.epiis.sportmanager.domain.model.aggregates.Posicion;

/**
 * Mapper entre el agregado {@link Posicion} y su DTO de salida.
 *
 * <p>Vive en la capa de aplicacion; conoce tanto el dominio como el
 * DTO. El adaptador primario (REST Controller) lo utiliza al construir
 * la respuesta del caso de uso {@code CalcularTablaPosiciones}.</p>
 */
public final class PosicionMapper {

    private PosicionMapper() {
    }

    /**
     * Convierte una {@link Posicion} en su DTO, indicando el nombre
     * del equipo.
     *
     * @param posicion agregado a mapear.
     * @param nombreEquipo nombre del equipo asociado (se consulta al
     *                     repositorio de equipos en el caso de uso).
     * @return DTO de la posicion.
     */
    public static PosicionDTO aDTO(Posicion posicion, String nombreEquipo) {
        return new PosicionDTO(
            posicion.equipoId(),
            nombreEquipo,
            posicion.partidosJugados(),
            posicion.partidosGanados(),
            posicion.partidosEmpatados(),
            posicion.partidosPerdidos(),
            posicion.puntosAFavor(),
            posicion.puntosEnContra(),
            posicion.diferenciaPuntos(),
            posicion.puntosTabla()
        );
    }
}
