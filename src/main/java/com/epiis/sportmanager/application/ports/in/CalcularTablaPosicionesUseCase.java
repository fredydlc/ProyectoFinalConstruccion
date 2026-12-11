package com.epiis.sportmanager.application.ports.in;

import com.epiis.sportmanager.application.dto.CalcularTablaPosicionesQuery;
import com.epiis.sportmanager.application.dto.TablaPosicionesDTO;

/**
 * Puerto de entrada: caso de uso {@code CalcularTablaPosiciones}.
 *
 * <p>Recalcula la tabla de posiciones de una categoria aplicando
 * {@code ReglaPuntuacion} a cada resultado oficial publicado. Unifica
 * el calculo que el AS-IS duplicaba entre {@code PosicionService} y
 * las reglas hardcodeadas, resolviendo el problema P-03 del Cap. I.</p>
 *
 * <p>Flujo:</p>
 * <ol>
 *   <li>Lista los partidos finalizados de la categoria.</li>
 *   <li>Para cada partido, obtiene su resultado oficial y aplica
 *       {@code ReglaPuntuacion.calcular(...)}.</li>
 *   <li>Acumula los puntos en {@code Posicion.aplicarResultado(...)}.</li>
 *   <li>Persiste las posiciones actualizadas con bloqueo optimista.</li>
 *   <li>Devuelve la tabla ordenada por clasificacion.</li>
 * </ol>
 */
public interface CalcularTablaPosicionesUseCase {

    TablaPosicionesDTO ejecutar(CalcularTablaPosicionesQuery query);
}
