package com.epiis.sportmanager.application.usecase;

import com.epiis.sportmanager.application.dto.RegistrarResultadoOficialCommand;
import com.epiis.sportmanager.application.dto.ResultadoOficialDTO;
import com.epiis.sportmanager.application.mapper.ResultadoMapper;
import com.epiis.sportmanager.application.ports.in.RegistrarResultadoOficialUseCase;
import com.epiis.sportmanager.application.ports.out.RepositorioPartidos;
import com.epiis.sportmanager.application.ports.out.RepositorioResultados;
import com.epiis.sportmanager.domain.exceptions.ResultadoYaPublicadoException;
import com.epiis.sportmanager.domain.model.aggregates.Partido;
import com.epiis.sportmanager.domain.model.aggregates.ResultadoOficial;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;

import java.util.Objects;

/**
 * Implementacion del caso de uso {@code RegistrarResultadoOficial}.
 *
 * <p>Orquesta la publicacion irreversible de un resultado oficial,
 * cumpliendo la restriccion de negocio critica del caso SportManager.
 * El metodo {@link #ejecutar(RegistrarResultadoOficialCommand)} es
 * la unidad de transaccion ACID: la implementacion (FASE 3) anotara
 * este metodo con {@code @Transactional} de Spring.</p>
 *
 * <p>El patrón Outbox se materializa en el adaptador
 * {@link RepositorioResultados#guardar(ResultadoOficial)}: el agregado
 * y sus eventos se persisten en la misma transaccion; la publicacion
 * asincrona al bus la realiza un procesador dedicado, no este caso
 * de uso.</p>
 *
 * <p>Vinculado al caso de prueba TC-01 del Cap. III.</p>
 */
public final class RegistrarResultadoOficialUseCaseImpl
    implements RegistrarResultadoOficialUseCase {

    private final RepositorioResultados repositorioResultados;
    private final RepositorioPartidos repositorioPartidos;

    public RegistrarResultadoOficialUseCaseImpl(
        RepositorioResultados repositorioResultados,
        RepositorioPartidos repositorioPartidos) {
        this.repositorioResultados = Objects.requireNonNull(repositorioResultados);
        this.repositorioPartidos = Objects.requireNonNull(repositorioPartidos);
    }

    @Override
    public ResultadoOficialDTO ejecutar(RegistrarResultadoOficialCommand command) {
        Objects.requireNonNull(command, "command");

        // 1. Rechazo de duplicados: si el partido ya tiene resultado oficial,
        //    se lanza excepcion. Garantiza la unicidad del resultado oficial.
        if (repositorioResultados.existeParaPartido(command.partidoId())) {
            ResultadoId resultadoId = repositorioResultados
                .buscarPorPartido(command.partidoId())
                .map(ResultadoOficial::id)
                .orElseGet(ResultadoId::generar);
            throw new ResultadoYaPublicadoException(resultadoId);
        }

        // 2. Recupera el partido para obtener su deporte.
        Partido partido = repositorioPartidos.buscarPorId(command.partidoId())
            .orElseThrow(() -> new IllegalArgumentException(
                "Partido no encontrado: " + command.partidoId()));
        Deporte deporte = partido.deporte();

        // 3. Crea el agregado ResultadoOficial via fabrica estatica:
        //    emite evento ResultadoOficialPublicado, deja el agregado inmutable.
        ResultadoOficial resultado = ResultadoOficial.publicar(
            command.partidoId(),
            deporte,
            command.marcador(),
            command.correlationId());

        // 4. Persiste agregado + eventos en la misma transaccion ACID (Outbox).
        //    La implementacion FASE 3 garantiza atomicidad con @Transactional.
        repositorioResultados.guardar(resultado);

        // 5. Devuelve DTO; el evento se publicara asincronamente via Outbox.
        return ResultadoMapper.aDTO(resultado);
    }
}
