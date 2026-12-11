package com.epiis.sportmanager.domain.model.aggregates;

import com.epiis.sportmanager.domain.model.valueobjects.CategoriaId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;

import java.util.Objects;

/**
 * Agregado {@code Categoria}: agrupacion de equipos que compiten
 * entre si bajo una misma disciplina y reglas.
 *
 * <p>Invariante: una categoria tiene una unica disciplina
 * {@link Deporte}; todos los partidos de la categoria se rigen por
 * la misma implementacion de
 * {@link com.epiis.sportmanager.domain.model.reglas.ReglaPuntuacion}.</p>
 */
public final class Categoria {

    private final CategoriaId id;
    private final String nombre;
    private final Deporte deporte;
    private final int maximoEquipos;
    private boolean abierta;

    public Categoria(CategoriaId id, String nombre, Deporte deporte, int maximoEquipos) {
        this.id = Objects.requireNonNull(id, "id");
        this.nombre = Objects.requireNonNull(nombre, "nombre");
        this.deporte = Objects.requireNonNull(deporte, "deporte");
        if (nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la categoria no puede estar vacio");
        }
        if (maximoEquipos <= 1) {
            throw new IllegalArgumentException(
                "El maximo de equipos debe ser mayor que 1: " + maximoEquipos);
        }
        this.maximoEquipos = maximoEquipos;
        this.abierta = true;
    }

    public void cerrarInscripcion() {
        this.abierta = false;
    }

    public void reabrirInscripcion() {
        this.abierta = true;
    }

    public CategoriaId id() {
        return id;
    }

    public String nombre() {
        return nombre;
    }

    public Deporte deporte() {
        return deporte;
    }

    public int maximoEquipos() {
        return maximoEquipos;
    }

    public boolean abierta() {
        return abierta;
    }
}
