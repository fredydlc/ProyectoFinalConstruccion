package com.epiis.sportmanager.infrastructure.persistence.adapter;

import com.epiis.sportmanager.application.ports.out.RepositorioResultadosEnVivo;
import com.epiis.sportmanager.domain.model.aggregates.ResultadoEnVivo;
import com.epiis.sportmanager.domain.model.events.EventoDominio;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;
import com.epiis.sportmanager.domain.model.valueobjects.Version;
import com.epiis.sportmanager.infrastructure.persistence.entity.OutboxEventoEntity;
import com.epiis.sportmanager.infrastructure.persistence.entity.ResultadoEnVivoEntity;
import com.epiis.sportmanager.infrastructure.persistence.repository.OutboxEventoJpaRepository;
import com.epiis.sportmanager.infrastructure.persistence.repository.ResultadoEnVivoJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Adaptador JPA del puerto {@link RepositorioResultadosEnVivo}.
 *
 * <p>El resultado en vivo es mutable durante el transcurso del partido;
 * el adaptador aplica bloqueo optimista via {@code @Version} en la
 * entidad. Si dos arbitros intentan actualizar el mismo marcador
 * simultaneamente, JPA lanza {@code OptimisticLockingFailureException}
 * que el manejador global mapea a HTTP 409 Conflict (control P-04
 * Tabla 5 Cap. III).</p>
 *
 * <p>Patrón Outbox: cada actualizacion persiste tambien los eventos
 * emitidos por el agregado en la tabla {@code outbox_eventos} dentro
 * de la misma transaccion.</p>
 */
@Component
public class ResultadoEnVivoRepositoryAdapter implements RepositorioResultadosEnVivo {

    private final ResultadoEnVivoJpaRepository jpaVivo;
    private final OutboxEventoJpaRepository jpaOutbox;

    public ResultadoEnVivoRepositoryAdapter(
        ResultadoEnVivoJpaRepository jpaVivo,
        OutboxEventoJpaRepository jpaOutbox) {
        this.jpaVivo = jpaVivo;
        this.jpaOutbox = jpaOutbox;
    }

    @Override
    @Transactional
    public void guardar(ResultadoEnVivo resultado) {
        ResultadoEnVivoEntity entity = jpaVivo.findByPartidoId(resultado.partidoId().valor())
            .orElseGet(() -> new ResultadoEnVivoEntity());
        entity.setId(resultado.id().valor());
        entity.setPartidoId(resultado.partidoId().valor());
        entity.setDeporte(resultado.deporte().name());
        entity.setMarcadorLocal(resultado.marcador().golesLocal());
        entity.setMarcadorVisitante(resultado.marcador().golesVisitante());
        entity.setPublicado(resultado.publicado());
        entity.setRevocado(resultado.revocado());
        // @Version gestionada por JPA: si la version no coincide con la persistida,
        // se lanza OptimisticLockingFailureException
        if (entity.getVersion() == null) {
            entity.setVersion(0L);
        } else {
            entity.setVersion(resultado.version().valor());
        }
        jpaVivo.save(entity);

        for (EventoDominio evento : resultado.eventos()) {
            OutboxEventoEntity outbox = new OutboxEventoEntity(
                "ResultadoEnVivo",
                resultado.id().valor(),
                evento.tipo(),
                serializarEvento(evento),
                evento.correlationId().valor(),
                evento.ocurridoEn());
            jpaOutbox.save(outbox);
        }
    }

    @Override
    public Optional<ResultadoEnVivo> buscarPorPartido(PartidoId partidoId) {
        return jpaVivo.findByPartidoId(partidoId.valor())
            .map(this::aDominio);
    }

    @Override
    @Transactional
    public void eliminar(PartidoId partidoId) {
        jpaVivo.deleteByPartidoId(partidoId.valor());
    }

    private ResultadoEnVivo aDominio(ResultadoEnVivoEntity entity) {
        return ResultadoEnVivo.reconstruir(
            ResultadoId.de(entity.getId()),
            PartidoId.de(entity.getPartidoId()),
            Deporte.valueOf(entity.getDeporte()),
            new Marcador(entity.getMarcadorLocal(), entity.getMarcadorVisitante()),
            entity.getPublicado(),
            entity.getRevocado(),
            new Version(entity.getVersion()));
    }

    private String serializarEvento(EventoDominio evento) {
        if (evento instanceof com.epiis.sportmanager.domain.model.events.ResultadoMarcadorActualizado e) {
            return "{\"tipo\":\"ResultadoMarcadorActualizado\","
                + "\"resultadoId\":\"" + e.resultadoId() + "\","
                + "\"partidoId\":\"" + e.partidoId() + "\","
                + "\"deporte\":\"" + e.deporte() + "\","
                + "\"marcadorLocal\":" + e.marcador().golesLocal() + ","
                + "\"marcadorVisitante\":" + e.marcador().golesVisitante() + ","
                + "\"correlationId\":\"" + e.correlationId() + "\"}";
        }
        if (evento instanceof com.epiis.sportmanager.domain.model.events.ResultadoRevocado e) {
            return "{\"tipo\":\"ResultadoRevocado\","
                + "\"resultadoId\":\"" + e.resultadoId() + "\","
                + "\"partidoId\":\"" + e.partidoId() + "\","
                + "\"deporte\":\"" + e.deporte() + "\","
                + "\"correlationId\":\"" + e.correlationId() + "\"}";
        }
        return "{\"tipo\":\"" + evento.tipo() + "\","
            + "\"correlationId\":\"" + evento.correlationId() + "\"}";
    }
}
