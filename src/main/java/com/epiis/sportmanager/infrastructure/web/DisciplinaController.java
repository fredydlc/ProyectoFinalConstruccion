package com.epiis.sportmanager.infrastructure.web;

import com.epiis.sportmanager.application.dto.DisciplinaDTO;
import com.epiis.sportmanager.application.dto.IncorporarDisciplinaCommand;
import com.epiis.sportmanager.application.ports.in.IncorporarDisciplinaUseCase;
import com.epiis.sportmanager.domain.model.reglas.ReglaPuntuacionFactory;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

/**
 * REST Controller para el caso de uso {@code IncorporarDisciplina}.
 *
 * <p>Endpoint: POST /api/disciplinas (Cap. III §3.4 - RBAC:
 * ORGANIZADOR).</p>
 *
 * <p>Registra una nueva implementacion de {@code ReglaPuntuacion} en la
 * fabrica via reflexion. Aplicacion concreta del principio OCP (Cap.
 * II §2.1): incorporar una disciplina nueva sin tocar codigo de
 * consumidores (TC-02).</p>
 */
@RestController
@RequestMapping("/api/disciplinas")
public class DisciplinaController {

    private final IncorporarDisciplinaUseCase useCase;
    private final ReglaPuntuacionFactory factory;

    public DisciplinaController(IncorporarDisciplinaUseCase useCase, ReglaPuntuacionFactory factory) {
        this.useCase = useCase;
        this.factory = factory;
    }

    @GetMapping
    public ResponseEntity<List<EstadoDisciplina>> listar() {
        List<EstadoDisciplina> lista = Arrays.stream(Deporte.values())
            .map(d -> new EstadoDisciplina(d.name(), factory.soporta(d)))
            .toList();
        return ResponseEntity.ok(lista);
    }

    @PostMapping
    public ResponseEntity<DisciplinaDTO> incorporar(
        @Valid @RequestBody IncorporarDisciplinaRequest request) {
        IncorporarDisciplinaCommand command = new IncorporarDisciplinaCommand(
            Deporte.parse(request.deporte()),
            request.claseImplementacion());
        DisciplinaDTO dto = useCase.ejecutar(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    public record EstadoDisciplina(String deporte, boolean activa) {
    }

    public record IncorporarDisciplinaRequest(
        @NotBlank(message = "deporte es obligatorio") String deporte,
        @NotBlank(message = "claseImplementacion es obligatoria") String claseImplementacion
    ) {
    }
}
