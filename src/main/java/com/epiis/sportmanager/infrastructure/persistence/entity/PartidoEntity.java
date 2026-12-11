package com.epiis.sportmanager.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "partidos")
public class PartidoEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "equipo_local_id", nullable = false)
    private UUID equipoLocalId;

    @Column(name = "equipo_visitante_id", nullable = false)
    private UUID equipoVisitanteId;

    @Column(name = "categoria_id", nullable = false)
    private UUID categoriaId;

    @Column(name = "deporte", nullable = false, length = 20)
    private String deporte;

    @Column(name = "programado_para", nullable = false)
    private Instant programadoPara;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    @Column(name = "marcador_local", nullable = false)
    private Integer marcadorLocal = 0;

    @Column(name = "marcador_visitante", nullable = false)
    private Integer marcadorVisitante = 0;

    public PartidoEntity() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getEquipoLocalId() { return equipoLocalId; }
    public void setEquipoLocalId(UUID equipoLocalId) { this.equipoLocalId = equipoLocalId; }
    public UUID getEquipoVisitanteId() { return equipoVisitanteId; }
    public void setEquipoVisitanteId(UUID equipoVisitanteId) { this.equipoVisitanteId = equipoVisitanteId; }
    public UUID getCategoriaId() { return categoriaId; }
    public void setCategoriaId(UUID categoriaId) { this.categoriaId = categoriaId; }
    public String getDeporte() { return deporte; }
    public void setDeporte(String deporte) { this.deporte = deporte; }
    public Instant getProgramadoPara() { return programadoPara; }
    public void setProgramadoPara(Instant programadoPara) { this.programadoPara = programadoPara; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = Objects.requireNonNull(estado); }
    public Integer getMarcadorLocal() { return marcadorLocal; }
    public void setMarcadorLocal(Integer marcadorLocal) { this.marcadorLocal = marcadorLocal; }
    public Integer getMarcadorVisitante() { return marcadorVisitante; }
    public void setMarcadorVisitante(Integer marcadorVisitante) { this.marcadorVisitante = marcadorVisitante; }
}
