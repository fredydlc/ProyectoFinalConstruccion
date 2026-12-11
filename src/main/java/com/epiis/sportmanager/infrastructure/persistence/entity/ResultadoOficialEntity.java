package com.epiis.sportmanager.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidad JPA para la tabla {@code resultados_oficiales} (append-only).
 *
 * <p>Materializa la restriccion de negocio critica del caso SportManager:
 * "no modificar resultados oficiales sin autorizacion ni historial".
 * El esquema SQL aplica constraint {@code UNIQUE(partido_id)} que
 * garantiza la unicidad del resultado oficial por partido.</p>
 *
 * <p>Una vez insertado un registro, el adaptador no expone operaciones
 * de actualizacion ni borrado: la immutabilidad es estructural, no
 * procedural.</p>
 */
@Entity
@Table(name = "resultados_oficiales")
public class ResultadoOficialEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "partido_id", nullable = false, updatable = false)
    private UUID partidoId;

    @Column(name = "deporte", nullable = false, updatable = false, length = 20)
    private String deporte;

    @Column(name = "marcador_local", nullable = false, updatable = false)
    private Integer marcadorLocal;

    @Column(name = "marcador_visitante", nullable = false, updatable = false)
    private Integer marcadorVisitante;

    @Column(name = "correlation_id", nullable = false, updatable = false)
    private UUID correlationId;

    @Column(name = "publicado_en", nullable = false, updatable = false)
    private Instant publicadoEn;

    @Column(name = "version", nullable = false)
    private Long version = 0L;

    public ResultadoOficialEntity() {
    }

    public ResultadoOficialEntity(UUID id, UUID partidoId, String deporte,
                                   Integer marcadorLocal, Integer marcadorVisitante,
                                   UUID correlationId, Instant publicadoEn, Long version) {
        this.id = Objects.requireNonNull(id);
        this.partidoId = Objects.requireNonNull(partidoId);
        this.deporte = Objects.requireNonNull(deporte);
        this.marcadorLocal = Objects.requireNonNull(marcadorLocal);
        this.marcadorVisitante = Objects.requireNonNull(marcadorVisitante);
        this.correlationId = Objects.requireNonNull(correlationId);
        this.publicadoEn = Objects.requireNonNull(publicadoEn);
        this.version = Objects.requireNonNull(version);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getPartidoId() { return partidoId; }
    public void setPartidoId(UUID partidoId) { this.partidoId = partidoId; }
    public String getDeporte() { return deporte; }
    public void setDeporte(String deporte) { this.deporte = deporte; }
    public Integer getMarcadorLocal() { return marcadorLocal; }
    public void setMarcadorLocal(Integer marcadorLocal) { this.marcadorLocal = marcadorLocal; }
    public Integer getMarcadorVisitante() { return marcadorVisitante; }
    public void setMarcadorVisitante(Integer marcadorVisitante) { this.marcadorVisitante = marcadorVisitante; }
    public UUID getCorrelationId() { return correlationId; }
    public void setCorrelationId(UUID correlationId) { this.correlationId = correlationId; }
    public Instant getPublicadoEn() { return publicadoEn; }
    public void setPublicadoEn(Instant publicadoEn) { this.publicadoEn = publicadoEn; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
