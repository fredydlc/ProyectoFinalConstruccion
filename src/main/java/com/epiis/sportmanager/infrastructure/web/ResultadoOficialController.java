package com.epiis.sportmanager.infrastructure.web;

import com.epiis.sportmanager.application.dto.RegistrarResultadoOficialCommand;
import com.epiis.sportmanager.application.dto.ResultadoOficialDTO;
import com.epiis.sportmanager.application.ports.in.RegistrarResultadoOficialUseCase;
import com.epiis.sportmanager.domain.model.valueobjects.CorrelationId;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST Controller para el caso de uso {@code RegistrarResultadoOficial}.
 *
 * <p>Endpoint: POST /api/resultados/oficiales (Cap. III §3.4 - RBAC:
 * ARBITRO u ORGANIZADOR).</p>
 *
 * <p>El cuerpo de la peticion se valida con Bean Validation antes de
 * construir el comando de aplicacion. La respuesta incluye el
 * identificador del resultado publicado y los eventos emitidos para
 * trazabilidad.</p>
 */
@RestController
@RequestMapping("/api/resultados")
public class ResultadoOficialController {

    private final RegistrarResultadoOficialUseCase useCase;

    public ResultadoOficialController(RegistrarResultadoOficialUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping("/oficiales")
    public ResponseEntity<ResultadoOficialDTO> registrar(
        @Valid @RequestBody RegistrarResultadoRequest request) {
        RegistrarResultadoOficialCommand command = new RegistrarResultadoOficialCommand(
            PartidoId.de(request.partidoId()),
            request.golesLocal(),
            request.golesVisitante(),
            CorrelationId.generar());
        ResultadoOficialDTO dto = useCase.ejecutar(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    /**
     * Request body para POST /api/resultados/oficiales.
     */
    public record RegistrarResultadoRequest(
        @NotNull(message = "partidoId es obligatorio") UUID partidoId,
        @NotNull(message = "golesLocal es obligatorio")
        @Min(value = 0, message = "golesLocal no puede ser negativo") Integer golesLocal,
        @NotNull(message = "golesVisitante es obligatorio")
        @Min(value = 0, message = "golesVisitante no puede ser negativo") Integer golesVisitante
    ) {
    }
}
