package com.epiis.sportmanager.infrastructure.persistence.repository;

import com.epiis.sportmanager.infrastructure.persistence.entity.OutboxEventoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface OutboxEventoJpaRepository extends JpaRepository<OutboxEventoEntity, Long> {

    /**
     * Consulta los eventos pendientes de publicacion al bus.
     *
     * <p>El procesador Outbox invoca esta consulta periodicamente;
     * marca los eventos como {@code publicado=true} tras confirmar
     * la publicacion al bus RabbitMQ (publisher confirms).</p>
     */
    @Query("SELECT e FROM OutboxEventoEntity e WHERE e.publicado = false ORDER BY e.creadoEn ASC")
    List<OutboxEventoEntity> findPendientes();

    /**
     * Marca un evento como publicado.
     */
    @Modifying
    @Query("UPDATE OutboxEventoEntity e SET e.publicado = true, e.publicadoEn = :instante, e.intentos = e.intentos + 1 WHERE e.id = :id")
    void marcarPublicado(Long id, Instant instante);

    /**
     * Incrementa el contador de intentos sin marcar como publicado
     * (para reintento con backoff exponencial).
     */
    @Modifying
    @Query("UPDATE OutboxEventoEntity e SET e.intentos = e.intentos + 1 WHERE e.id = :id")
    void registrarIntentoFallido(Long id);

    /**
     * Verifica si ya existe un evento con el correlationId dado (para
     * idempotencia en el lado del productor; el consumidor tambien la
     * aplica).
     */
    boolean existsByCorrelationId(UUID correlationId);
}
