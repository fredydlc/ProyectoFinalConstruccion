package com.epiis.sportmanager.domain.model.reglas;

import com.epiis.sportmanager.domain.exceptions.DeporteNoSoportadoException;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Fabrica de implementaciones de {@link ReglaPuntuacion}.
 *
 * <p>Aplicacion del patron Factory (Cap. II §2.2 del informe):
 * encapsula la instanciacion de la implementacion concreta a partir
 * del deporte del partido. Los consumidores
 * ({@code ResultadoService}, {@code PosicionService}) nunca
 * referencian clases concretas; solo conocen esta fabrica y la
 * abstraccion {@link ReglaPuntuacion}.</p>
 *
 * <p>Cumplimiento de OCP: la incorporacion de una disciplina nueva
 * (p.ej. TENIS, NATACION) se realiza invocando {@link #registrar(ReglaPuntuacion)}
 * en el arranque de la aplicacion, sin modificar el codigo de la
 * fabrica ni el de los consumidores. El registro por configuracion
 * o reflexion se aborda en la FASE 2 (capa de aplicacion).</p>
 *
 * <p>Cumplimiento de DIP: la fabrica es la unica componente del
 * sistema que conoce el catalogo concreto de implementaciones;
 * el dominio y la aplicacion dependen de la abstraccion.</p>
 */
public final class ReglaPuntuacionFactory {

    private final Map<Deporte, ReglaPuntuacion> reglas;

    public ReglaPuntuacionFactory() {
        this.reglas = new EnumMap<>(Deporte.class);
        registrar(new FutbolReglaPuntuacion());
        registrar(new VoleibolReglaPuntuacion());
    }

    /**
     * Registra una implementacion de {@link ReglaPuntuacion}.
     *
     * <p>Permite anadir disciplinas nuevas en runtime sin modificar
     * la fabrica. Si ya existe una regla para el mismo deporte, se
     * reemplaza.</p>
     *
     * @param regla implementacion a registrar; no nula.
     */
    public void registrar(ReglaPuntuacion regla) {
        Objects.requireNonNull(regla, "La regla no puede ser nula");
        reglas.put(regla.deporte(), regla);
    }

    /**
     * Obtiene la regla de puntuacion para el deporte indicado.
     *
     * @param deporte disciplina del partido.
     * @return la implementacion registrada; nunca nula.
     * @throws DeporteNoSoportadoException si no hay implementacion
     *         registrada para el deporte solicitado.
     */
    public ReglaPuntuacion crear(Deporte deporte) {
        Objects.requireNonNull(deporte, "El deporte no puede ser nulo");
        ReglaPuntuacion regla = reglas.get(deporte);
        if (regla == null) {
            throw new DeporteNoSoportadoException(deporte);
        }
        return regla;
    }

    /**
     * Consulta si una disciplina esta soportada sin lanzar excepcion.
     *
     * @param deporte disciplina a consultar.
     * @return {@code true} si hay implementacion registrada.
     */
    public boolean soporta(Deporte deporte) {
        return reglas.containsKey(deporte);
    }

    /**
     * Devuelve el numero de disciplinas registradas.
     *
     * @return conteo de reglas disponibles.
     */
    public int totalReglasRegistradas() {
        return reglas.size();
    }
}
