package com.epiis.sportmanager.domain.exceptions;

/**
 * Se lanza cuando un marcador viola las invariantes del dominio deportivo:
 * anotaciones negativas o no enteras.
 *
 * <p>El constructor compacto de {@code Marcador} valida los valores
 * no negativos y delega a esta excepcion para preservar la consistencia
 * del modelo. Cualquier adaptador primario que reciba marcadores
 * invalidos desde la capa de presentacion debe propagar esta excepcion
 * al manejador global de errores.</p>
 */
public class MarcadorInvalidoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int golesLocal;
    private final int golesVisitante;

    public MarcadorInvalidoException(int golesLocal, int golesVisitante) {
        super("Marcador invalido: local=" + golesLocal + ", visitante=" + golesVisitante
              + ". Las anotaciones no pueden ser negativas.");
        this.golesLocal = golesLocal;
        this.golesVisitante = golesVisitante;
    }

    public int golesLocal() {
        return golesLocal;
    }

    public int golesVisitante() {
        return golesVisitante;
    }
}
