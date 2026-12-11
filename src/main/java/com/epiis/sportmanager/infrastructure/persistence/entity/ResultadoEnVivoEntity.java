package com.epiis.sportmanager.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Objects;
import java.util.UUID;

/**
 * Entidad JPA para la tabla {@code resultados_en_vivo} (mutable).
 *
 * <p>A diferencia de {@link ResultadoOficialEntity}, esta entidad admite
 * actualizacion durante el transcurso del partido y bloqueo optimista
 * via {@code @Version}.</p>
 */
@Entity
@Table(name = "resultados_en_vivo")
public class ResultadoEnVivoEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "partido_id", nullable = false)
    private UUID partidoId;

    @Column(name = "deporte", nullable = false, length = 20)
    private String deporte;

    @Column(name = "marcador_local", nullable = false)
    private Integer marcadorLocal = 0;

    @Column(name = "marcador_visitante", nullable = false)
    private Integer marcadorVisitante = 0;

    @Column(name = "publicado", nullable = false)
    private Boolean publicado = false;

    @Column(name = "revocado", nullable = false)
    private Boolean revocado = false;

    @jakarta.persistence.Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    public ResultadoEnVivoEntity() {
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
    public Boolean getPublicado() { return publicado; }
    public void setPublicado(Boolean publicado) { this.publicado = publicado; }
    public Boolean getRevocado() { return revocado; }
    public void setRevocado(Boolean revocado) { this.revocado = revocado; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
