package com.epiis.sportmanager.domain.model.aggregates;

import com.epiis.sportmanager.domain.model.valueobjects.CategoriaId;
import com.epiis.sportmanager.domain.model.valueobjects.EquipoId;

import java.util.Objects;

/**
 * Agregado {@code Equipo}: conjunto de jugadores que participan en
 * una categoria.
 *
 * <p>Invariante: un equipo pertenece a una unica categoria y no
 * puede cambiar de categoria durante un campeonato en curso. El
 * identificador {@link EquipoId} es inmutable.</p>
 */
public final class Equipo {

    private final EquipoId id;
    private final CategoriaId categoriaId;
    private final String nombre;
    private final String delegado;
    private boolean activo;

    public Equipo(EquipoId id, CategoriaId categoriaId, String nombre, String delegado) {
        this.id = Objects.requireNonNull(id, "id");
        this.categoriaId = Objects.requireNonNull(categoriaId, "categoriaId");
        this.nombre = Objects.requireNonNull(nombre, "nombre");
        this.delegado = Objects.requireNonNull(delegado, "delegado");
        if (nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del equipo no puede estar vacio");
        }
        if (delegado.isBlank()) {
            throw new IllegalArgumentException("El delegado no puede estar vacio");
        }
        this.activo = true;
    }

    public void desactivar() {
        this.activo = false;
    }

    public void reactivar() {
        this.activo = true;
    }

    public EquipoId id() {
        return id;
    }

    public CategoriaId categoriaId() {
        return categoriaId;
    }

    public String nombre() {
        return nombre;
    }

    public String delegado() {
        return delegado;
    }

    public boolean activo() {
        return activo;
    }
}
