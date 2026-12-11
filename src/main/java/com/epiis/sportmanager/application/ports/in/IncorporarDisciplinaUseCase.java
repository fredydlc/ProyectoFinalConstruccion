package com.epiis.sportmanager.application.ports.in;

import com.epiis.sportmanager.application.dto.DisciplinaDTO;
import com.epiis.sportmanager.application.dto.IncorporarDisciplinaCommand;

/**
 * Puerto de entrada: caso de uso {@code IncorporarDisciplina}.
 *
 * <p>Registra una nueva implementacion de {@code ReglaPuntuacion} en
 * la fabrica, permitiendo incorporar deportes nuevos sin tocar el
 * codigo de los casos de uso ni de los servicios de dominio.
 * Aplicacion concreta del principio OCP (Cap. II §2.1).</p>
 *
 * <p>Flujo:</p>
 * <ol>
 *   <li>Recibe el nombre de la disciplina y la clase implementacion
 *       (cargada por reflexion o por configuracion).</li>
 *   <li>Verifica que la implementacion cumpla el contrato LSP:
 *       {@code calcular(...)} devuelve {@code Puntos} no negativo,
 *       no nulo.</li>
 *   <li>Invoca {@code ReglaPuntuacionFactory.registrar(...)}.</li>
 *   <li>Devuelve el DTO de la disciplina registrada.</li>
 * </ol>
 *
 * <p>Vinculado al caso de prueba TC-02 del Cap. III: incorporacion de
 * TENIS respetando LSP.</p>
 */
public interface IncorporarDisciplinaUseCase {

    DisciplinaDTO ejecutar(IncorporarDisciplinaCommand command);
}
