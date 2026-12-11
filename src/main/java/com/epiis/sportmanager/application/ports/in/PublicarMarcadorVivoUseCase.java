package com.epiis.sportmanager.application.ports.in;

import com.epiis.sportmanager.application.dto.MarcadorVivoDTO;
import com.epiis.sportmanager.application.dto.PublicarMarcadorVivoCommand;

/**
 * Puerto de entrada: caso de uso {@code PublicarMarcadorVivo}.
 *
 * <p>Actualiza el marcador en vivo de un partido en curso y publica
 * el evento {@code ResultadoMarcadorActualizado} al bus de eventos.
 * El portal publico recibe la actualizacion via WebSocket a traves
 * del puerto {@code PublicadorVivo}.</p>
 *
 * <p>Flujo:</p>
 * <ol>
 *   <li>Recupera el {@code ResultadoEnVivo} del partido; si no existe,
 *       lo crea con marcador 0-0.</li>
 *   <li>Invoca {@code ResultadoEnVivo.actualizarMarcador(...)} — emite
 *       evento {@code ResultadoMarcadorActualizado}.</li>
 *   <li>Persiste via {@code RepositorioResultadosEnVivo} (Outbox).</li>
 *   <li>Publica el marcador via {@code PublicadorVivo.publicarMarcador(...)}
 *       con Circuit Breaker ante fallos del bus.</li>
 * </ol>
 *
 * <p>Vinculado al caso de prueba TC-03 del Cap. III: publicacion en
 * vivo sobrevive a fallo transitorio del bus.</p>
 */
public interface PublicarMarcadorVivoUseCase {

    MarcadorVivoDTO ejecutar(PublicarMarcadorVivoCommand command);
}
