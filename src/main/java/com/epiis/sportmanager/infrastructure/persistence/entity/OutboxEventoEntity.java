package com.epiis.sportmanager.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidad JPA para la tabla {@code outbox_eventos} (patron Outbox).
 *
 * <p>Cada evento de dominio emitido por un agregado se persiste en esta
 * tabla en la misma transaccion ACID que el agregado. Un procesador
 * asincrono lee los eventos no publicados y los envia al bus RabbitMQ
 * con confirmaciones de publisher.</p>
 *
 * <p>La idempotencia por {@code correlationId} se garantiza en el
 * consumidor: si el mismo evento se publica dos veces por reintento
 * del Outbox, el receptor lo descarta (control P-04 Tabla 5 Cap. III).</p>
 */
@Entity
@Table(name = "outbox_eventos")
public class OutboxEventoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "aggregate_type", nullable = false, length = 50)
    private String aggregateType;

    @Column(name = "aggregate_id", nullable = false)
    private UUID aggregateId;

    @Column(name = "event_type", nullable = false, length = 80)
    private String eventType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", nullable = false, columnDefinition = "jsonb")
    private String payload;

    @Column(name = "correlation_id", nullable = false)
    private UUID correlationId;

    @Column(name = "ocurrido_en", nullable = false)
    private Instant ocurridoEn;

    @Column(name = "publicado", nullable = false)
    private Boolean publicado = false;

    @Column(name = "publicado_en")
    private Instant publicadoEn;

    @Column(name = "intentos", nullable = false)
    private Integer intentos = 0;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn = Instant.now();

    public OutboxEventoEntity() {
    }

    public OutboxEventoEntity(String aggregateType, UUID aggregateId, String eventType,
                               String payload, UUID correlationId, Instant ocurridoEn) {
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.payload = payload;
        this.correlationId = correlationId;
        this.ocurridoEn = ocurridoEn;
    }

    public Long getId() { return id; }
    public String getAggregateType() { return aggregateType; }
    public void setAggregateType(String aggregateType) { this.aggregateType = aggregateType; }
    public UUID getAggregateId() { return aggregateId; }
    public void setAggregateId(UUID aggregateId) { this.aggregateId = aggregateId; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getPayload() { return payload; }
    public void setPayload(String payload) { this.payload = payload; }
    public UUID getCorrelationId() { return correlationId; }
    public void setCorrelationId(UUID correlationId) { this.correlationId = correlationId; }
    public Instant getOcurridoEn() { return ocurridoEn; }
    public void setOcurridoEn(Instant ocurridoEn) { this.ocurridoEn = ocurridoEn; }
    public Boolean getPublicado() { return publicado; }
    public void setPublicado(Boolean publicado) { this.publicado = publicado; }
    public Instant getPublicadoEn() { return publicadoEn; }
    public void setPublicadoEn(Instant publicadoEn) { this.publicadoEn = publicadoEn; }
    public Integer getIntentos() { return intentos; }
    public void setIntentos(Integer intentos) { this.intentos = intentos; }
    public Instant getCreadoEn() { return creadoEn; }
}
