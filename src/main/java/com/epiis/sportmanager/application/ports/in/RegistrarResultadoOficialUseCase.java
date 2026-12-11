package com.epiis.sportmanager.application.ports.in;

import com.epiis.sportmanager.application.dto.RegistrarResultadoOficialCommand;
import com.epiis.sportmanager.application.dto.ResultadoOficialDTO;

/**
 * Puerto de entrada: caso de uso {@code RegistrarResultadoOficial}.
 *
 * <p>Orquesta la publicacion irreversible de un resultado oficial,
 * satisfaciendo la restriccion de negocio critica del caso
 * SportManager: "no modificar resultados oficiales sin autorizacion
 * ni historial".</p>
 *
 * <p>Flujo:</p>
 * <ol>
 *   <li>Verifica que el partido no tenga ya resultado oficial (rechazo
 *       de duplicados).</li>
 *   <li>Valida el marcador contra {@code ReglaPuntuacion}.</li>
 *   <li>Crea {@code ResultadoOficial.publicar(...)} — emite evento
 *       {@code ResultadoOficialPublicado}.</li>
 *   <li>Persiste el agregado + eventos via {@code RepositorioResultados}
 *       (patron Outbox en la misma transaccion ACID).</li>
 *   <li>Devuelve el DTO del resultado publicado.</li>
 * </ol>
 *
 * <p>Vinculado al caso de prueba TC-01 del Cap. III.</p>
 */
public interface RegistrarResultadoOficialUseCase {

    ResultadoOficialDTO ejecutar(RegistrarResultadoOficialCommand command);
}
