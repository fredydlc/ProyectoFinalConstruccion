package com.epiis.sportmanager.infrastructure.persistence.adapter;

import com.epiis.sportmanager.application.ports.out.RepositorioResultados;
import com.epiis.sportmanager.domain.model.aggregates.ResultadoOficial;
import com.epiis.sportmanager.domain.model.events.EventoDominio;
import com.epiis.sportmanager.domain.model.events.ResultadoOficialPublicado;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;
import com.epiis.sportmanager.domain.model.valueobjects.Version;
import com.epiis.sportmanager.infrastructure.persistence.entity.OutboxEventoEntity;
import com.epiis.sportmanager.infrastructure.persistence.entity.ResultadoOficialEntity;
import com.epiis.sportmanager.infrastructure.persistence.repository.OutboxEventoJpaRepository;
import com.epiis.sportmanager.infrastructure.persistence.repository.ResultadoOficialJpaRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

/**
 * Adaptador JPA del puerto {@link RepositorioResultados}.
 *
 * <p>Implementa el patrón Outbox (Cap. III §3.4): persiste el agregado
 * {@link ResultadoOficial} y los eventos de dominio pendientes en la
 * misma transaccion ACID. La publicacion asincrona al bus la realiza
 * {@link com.epiis.sportmanager.infrastructure.messaging.OutboxEventPublisher}.</p>
 *
 * <p>La tabla {@code resultados_oficiales} es append-only por diseño
 * del esquema SQL: no se exponen operaciones de update ni delete. La
 * immutabilidad del resultado oficial es una propiedad estructural,
 * no procedural.</p>
 */
@Component
public class ResultadoOficialRepositoryAdapter implements RepositorioResultados {

    private static final ObjectMapper JSON = new ObjectMapper();

    private final ResultadoOficialJpaRepository jpaResultados;
    private final OutboxEventoJpaRepository jpaOutbox;

    public ResultadoOficialRepositoryAdapter(
        ResultadoOficialJpaRepository jpaResultados,
        OutboxEventoJpaRepository jpaOutbox) {
        this.jpaResultados = jpaResultados;
        this.jpaOutbox = jpaOutbox;
    }

    @Override
    @Transactional
    public void guardar(ResultadoOficial resultado) {
        // 1. Persistir el agregado (append-only: solo INSERT)
        ResultadoOficialEntity entity = new ResultadoOficialEntity(
            resultado.id().valor(),
            resultado.partidoId().valor(),
            resultado.deporte().name(),
            resultado.marcador().golesLocal(),
            resultado.marcador().golesVisitante(),
            primerEvento(resultado).correlationId().valor(),
            primerEvento(resultado).ocurridoEn(),
            resultado.version().valor());
        jpaResultados.save(entity);

        // 2. Persistir los eventos en el Outbox (misma transaccion ACID)
        for (EventoDominio evento : resultado.eventos()) {
            OutboxEventoEntity outbox = new OutboxEventoEntity(
                "ResultadoOficial",
                resultado.id().valor(),
                evento.tipo(),
                serializarEvento(evento),
                evento.correlationId().valor(),
                evento.ocurridoEn());
            jpaOutbox.save(outbox);
        }
    }

    @Override
    public Optional<ResultadoOficial> buscarPorId(ResultadoId id) {
        return jpaResultados.findById(id.valor())
            .map(this::aDominio);
    }

    @Override
    public Optional<ResultadoOficial> buscarPorPartido(PartidoId partidoId) {
        return jpaResultados.findByPartidoId(partidoId.valor())
            .map(this::aDominio);
    }

    @Override
    public boolean existeParaPartido(PartidoId partidoId) {
        return jpaResultados.existsByPartidoId(partidoId.valor());
    }

    private ResultadoOficial aDominio(ResultadoOficialEntity entity) {
        return ResultadoOficial.reconstruir(
            ResultadoId.de(entity.getId()),
            PartidoId.de(entity.getPartidoId()),
            Deporte.valueOf(entity.getDeporte()),
            new com.epiis.sportmanager.domain.model.valueobjects.Marcador(
                entity.getMarcadorLocal(), entity.getMarcadorVisitante()),
            new Version(entity.getVersion()));
    }

    private ResultadoOficialPublicado primerEvento(ResultadoOficial resultado) {
        return resultado.eventos().stream()
            .filter(e -> e instanceof ResultadoOficialPublicado)
            .map(e -> (ResultadoOficialPublicado) e)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException(
                "ResultadoOficial sin evento ResultadoOficialPublicado: " + resultado.id()));
    }

    private String serializarEvento(EventoDominio evento) {
        try {
            if (evento instanceof ResultadoOficialPublicado e) {
                return JSON.writeValueAsString(Map.of(
                    "tipo", "ResultadoOficialPublicado",
                    "resultadoId", e.resultadoId().toString(),
                    "partidoId", e.partidoId().toString(),
                    "deporte", e.deporte().name(),
                    "marcadorLocal", e.marcadorFinal().golesLocal(),
                    "marcadorVisitante", e.marcadorFinal().golesVisitante(),
                    "correlationId", e.correlationId().toString()));
            }
            return JSON.writeValueAsString(Map.of("tipo", evento.tipo()));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("No se pudo serializar evento Outbox", ex);
        }
    }
}
