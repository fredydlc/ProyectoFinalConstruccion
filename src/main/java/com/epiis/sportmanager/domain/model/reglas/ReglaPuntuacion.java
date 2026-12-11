package com.epiis.sportmanager.domain.model.reglas;

import com.epiis.sportmanager.domain.model.aggregates.Resultado;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.Puntos;

/**
 * Contrato polimorfico para las reglas de puntuacion de cada disciplina.
 *
 * <p>Aplicacion conjunta de los patrones Strategy (familia de algoritmos
 * intercambiables) y de los principios OCP + DIP (Cap. II §2.1 del
 * informe). Los servicios {@code ResultadoService} y
 * {@code PosicionService} dependen exclusivamente de esta abstraccion,
 * nunca de implementaciones concretas; la seleccion de la implementacion
 * se delega a {@link ReglaPuntuacionFactory}.</p>
 *
 * <p>Contrato:</p>
 * <ul>
 *   <li>{@link #deporte()} identifica la disciplina cubierta por la
 *       implementacion.</li>
 *   <li>{@link #calcular(Resultado)} devuelve los {@link Puntos}
 *       otorgados al equipo local y al equipo visitante a partir del
 *       resultado; postcondicion: no nulo, no negativo.</li>
 *   <li>{@link #validar(Resultado)} comprueba que el marcador del
 *       resultado es consistente con las reglas de la disciplina
 *       (p.ej. un marcador de futbol no puede tener sets).</li>
 * </ul>
 *
 * <p>Cumplimiento de LSP: cualquier implementacion nueva (p.ej.
 * {@code TenisReglaPuntuacion}) debe respetar las postcondiciones del
 * supertype. El caso de prueba TC-02 del Cap. III verifica
 * explicitamente este contrato al incorporar TENIS como disciplina
 * nueva.</p>
 */
public interface ReglaPuntuacion {

    Deporte deporte();

    Puntos calcular(Resultado resultado);

    boolean validar(Resultado resultado);
}
