package com.epiis.sportmanager.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Objects;
import java.util.UUID;

/**
 * Entidad JPA para la tabla {@code categorias}.
 *
 * <p>Mapea el agregado de dominio {@code Categoria} a la persistencia.
 * El mapeo es deliberadamente plano: el ORM no entiende de agregados
 * DDD; la traduccion entre entidad JPA y agregado de dominio la
 * realiza el {@code RepositoryAdapter} correspondiente.</p>
 */
@Entity
@Table(name = "categorias")
public class CategoriaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "deporte", nullable = false, length = 20)
    private String deporte;

    @Column(name = "maximo_equipos", nullable = false)
    private Integer maximoEquipos;

    @Column(name = "abierta", nullable = false)
    private Boolean abierta = true;

    public CategoriaEntity() {
    }

    public CategoriaEntity(UUID id, String nombre, String deporte,
                            Integer maximoEquipos, Boolean abierta) {
        this.id = Objects.requireNonNull(id);
        this.nombre = Objects.requireNonNull(nombre);
        this.deporte = Objects.requireNonNull(deporte);
        this.maximoEquipos = Objects.requireNonNull(maximoEquipos);
        this.abierta = Objects.requireNonNull(abierta);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDeporte() { return deporte; }
    public void setDeporte(String deporte) { this.deporte = deporte; }
    public Integer getMaximoEquipos() { return maximoEquipos; }
    public void setMaximoEquipos(Integer maximoEquipos) { this.maximoEquipos = maximoEquipos; }
    public Boolean getAbierta() { return abierta; }
    public void setAbierta(Boolean abierta) { this.abierta = abierta; }
}
