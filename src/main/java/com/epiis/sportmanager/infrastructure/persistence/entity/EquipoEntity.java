package com.epiis.sportmanager.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "equipos")
public class EquipoEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "categoria_id", nullable = false)
    private UUID categoriaId;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "delegado", nullable = false, length = 100)
    private String delegado;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    public EquipoEntity() {
    }

    public EquipoEntity(UUID id, UUID categoriaId, String nombre, String delegado, Boolean activo) {
        this.id = Objects.requireNonNull(id);
        this.categoriaId = Objects.requireNonNull(categoriaId);
        this.nombre = Objects.requireNonNull(nombre);
        this.delegado = Objects.requireNonNull(delegado);
        this.activo = Objects.requireNonNull(activo);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getCategoriaId() { return categoriaId; }
    public void setCategoriaId(UUID categoriaId) { this.categoriaId = categoriaId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDelegado() { return delegado; }
    public void setDelegado(String delegado) { this.delegado = delegado; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}
