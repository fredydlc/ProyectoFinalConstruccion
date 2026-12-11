package com.epiis.sportmanager.infrastructure.web;

import com.epiis.sportmanager.application.dto.MarcadorVivoDTO;
import com.epiis.sportmanager.application.dto.PublicarMarcadorVivoCommand;
import com.epiis.sportmanager.application.ports.in.PublicarMarcadorVivoUseCase;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST Controller para el caso de uso {@code PublicarMarcadorVivo}.
 *
 * <p>Endpoint: POST /api/partidos/{id}/marcador-vivo (Cap. III §3.4 -
 * RBAC: ARBITRO).</p>
 *
 * <p>El marcador se publica en vivo al portal publico via WebSocket
 * con Resilience4j Circuit Breaker; si el bus falla transitoriamente,
 * el evento persiste en el Outbox y se reprocesa (TC-03).</p>
 */
@RestController
@RequestMapping("/api/partidos")
public class MarcadorVivoController {

    private final PublicarMarcadorVivoUseCase useCase;

    public MarcadorVivoController(PublicarMarcadorVivoUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping("/{partidoId}/marcador-vivo")
    public ResponseEntity<MarcadorVivoDTO> publicar(
        @PathVariable UUID partidoId,
        @Valid @RequestBody PublicarMarcadorRequest request) {
        PublicarMarcadorVivoCommand command = PublicarMarcadorVivoCommand.de(
            PartidoId.de(partidoId),
            request.golesLocal(),
            request.golesVisitante());
        MarcadorVivoDTO dto = useCase.ejecutar(command);
        return ResponseEntity.status(HttpStatus.OK).body(dto);
    }

    public record PublicarMarcadorRequest(
        @NotNull(message = "golesLocal es obligatorio")
        @Min(value = 0, message = "golesLocal no puede ser negativo") Integer golesLocal,
        @NotNull(message = "golesVisitante es obligatorio")
        @Min(value = 0, message = "golesVisitante no puede ser negativo") Integer golesVisitante
    ) {
    }
}
