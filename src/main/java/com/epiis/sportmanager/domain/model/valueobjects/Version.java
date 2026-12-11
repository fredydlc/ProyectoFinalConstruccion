package com.epiis.sportmanager.domain.model.valueobjects;

/**
 * Version monotona creciente para bloqueo optimista sobre agregados.
 *
 * <p>Value Object inmutable. El repositorio append-only de
 * ResultadoOficial lo incrementa en cada persistencia; las colisiones
 * de concurrencia (p.ej. arbitro y delegado actualizando
 * simultaneamente) se detectan comparando la version esperada con la
 * version almacenada, conforme al control P-04 declarado en la Tabla 5
 * del Cap. III (JPA @Version + Event Sourcing).</p>
 *
 * <p>La version inicia en 0 para un agregado recien creado y se
 * incrementa en 1 con cada actualizacion persistida.</p>
 */
public record Version(long valor) {

    public Version {
        if (valor < 0) {
            throw new IllegalArgumentException("Version no puede ser negativa: " + valor);
        }
    }

    public static Version inicial() {
        return new Version(0L);
    }

    public Version siguiente() {
        return new Version(valor + 1);
    }

    public boolean esInicial() {
        return valor == 0L;
    }
}
