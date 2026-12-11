package com.epiis.sportmanager.application.mapper;

import com.epiis.sportmanager.application.dto.ResultadoOficialDTO;
import com.epiis.sportmanager.domain.model.aggregates.ResultadoOficial;
import com.epiis.sportmanager.domain.model.events.EventoDominio;
import com.epiis.sportmanager.domain.model.events.ResultadoOficialPublicado;

import java.time.Instant;
import java.util.List;

/**
 * Mapper entre el agregado {@link ResultadoOficial} y su DTO de salida.
 *
 * <p>Los mappers viven en la capa de aplicacion porque conocen tanto
 * el dominio como los DTO. El dominio no conoce los DTO (regla de
 * dependencia del Cap. II); los DTO no conocen la estructura interna
 * del dominio.</p>
 *
 * <p>El mapper extrae el instante de publicacion del primer evento
 * {@link ResultadoOficialPublicado} emitido por el agregado, ya que
 * la publicacion es univoca e irreversible.</p>
 */
public final class ResultadoMapper {

    private ResultadoMapper() {
    }

    /**
     * Convierte un {@link ResultadoOficial} en su DTO de salida.
     *
     * @param resultado agregado a mapear.
     * @return DTO con los campos relevantes para el adaptador primario.
     */
    public static ResultadoOficialDTO aDTO(ResultadoOficial resultado) {
        Instant publicadoEn = resultado.eventos().stream()
            .filter(e -> e instanceof ResultadoOficialPublicado)
            .map(EventoDominio::ocurridoEn)
            .findFirst()
            .orElse(Instant.now());
        List<String> eventosEmitidos = resultado.eventos().stream()
            .map(EventoDominio::nombreTipo)
            .toList();
        return new ResultadoOficialDTO(
            resultado.id(),
            resultado.partidoId(),
            resultado.marcador().golesLocal(),
            resultado.marcador().golesVisitante(),
            resultado.deporte(),
            resultado.publicado(),
            resultado.version(),
            publicadoEn,
            eventosEmitidos
        );
    }
}
