package com.epiis.sportmanager.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidad JPA para la tabla {@code posiciones} (mutable con bloqueo optimista).
 */
@Entity
@Table(name = "posiciones")
@IdClass(PosicionEntity.Pk.class)
public class PosicionEntity {

    @Id
    @Column(name = "equipo_id", nullable = false)
    private UUID equipoId;

    @Id
    @Column(name = "categoria_id", nullable = false)
    private UUID categoriaId;

    @Column(name = "deporte", nullable = false, length = 20)
    private String deporte;

    @Column(name = "partidos_jugados", nullable = false)
    private Integer partidosJugados = 0;

    @Column(name = "partidos_ganados", nullable = false)
    private Integer partidosGanados = 0;

    @Column(name = "partidos_empatados", nullable = false)
    private Integer partidosEmpatados = 0;

    @Column(name = "partidos_perdidos", nullable = false)
    private Integer partidosPerdidos = 0;

    @Column(name = "puntos_a_favor", nullable = false)
    private Integer puntosAFavor = 0;

    @Column(name = "puntos_en_contra", nullable = false)
    private Integer puntosEnContra = 0;

    @Column(name = "puntos_tabla", nullable = false)
    private Integer puntosTabla = 0;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    public PosicionEntity() {
    }

    public UUID getEquipoId() { return equipoId; }
    public void setEquipoId(UUID equipoId) { this.equipoId = equipoId; }
    public UUID getCategoriaId() { return categoriaId; }
    public void setCategoriaId(UUID categoriaId) { this.categoriaId = categoriaId; }
    public String getDeporte() { return deporte; }
    public void setDeporte(String deporte) { this.deporte = deporte; }
    public Integer getPartidosJugados() { return partidosJugados; }
    public void setPartidosJugados(Integer partidosJugados) { this.partidosJugados = partidosJugados; }
    public Integer getPartidosGanados() { return partidosGanados; }
    public void setPartidosGanados(Integer partidosGanados) { this.partidosGanados = partidosGanados; }
    public Integer getPartidosEmpatados() { return partidosEmpatados; }
    public void setPartidosEmpatados(Integer partidosEmpatados) { this.partidosEmpatados = partidosEmpatados; }
    public Integer getPartidosPerdidos() { return partidosPerdidos; }
    public void setPartidosPerdidos(Integer partidosPerdidos) { this.partidosPerdidos = partidosPerdidos; }
    public Integer getPuntosAFavor() { return puntosAFavor; }
    public void setPuntosAFavor(Integer puntosAFavor) { this.puntosAFavor = puntosAFavor; }
    public Integer getPuntosEnContra() { return puntosEnContra; }
    public void setPuntosEnContra(Integer puntosEnContra) { this.puntosEnContra = puntosEnContra; }
    public Integer getPuntosTabla() { return puntosTabla; }
    public void setPuntosTabla(Integer puntosTabla) { this.puntosTabla = puntosTabla; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    /** Clave compuesta para la entidad PosicionEntity. */
    public static final class Pk implements Serializable {
        private UUID equipoId;
        private UUID categoriaId;

        public Pk() {
        }

        public Pk(UUID equipoId, UUID categoriaId) {
            this.equipoId = equipoId;
            this.categoriaId = categoriaId;
        }

        public UUID getEquipoId() { return equipoId; }
        public void setEquipoId(UUID equipoId) { this.equipoId = equipoId; }
        public UUID getCategoriaId() { return categoriaId; }
        public void setCategoriaId(UUID categoriaId) { this.categoriaId = categoriaId; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Pk pk)) return false;
            return Objects.equals(equipoId, pk.equipoId)
                && Objects.equals(categoriaId, pk.categoriaId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(equipoId, categoriaId);
        }
    }
}
