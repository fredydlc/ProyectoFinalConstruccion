package com.epiis.sportmanager.infrastructure.web;

import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.infrastructure.persistence.entity.CategoriaEntity;
import com.epiis.sportmanager.infrastructure.persistence.entity.EquipoEntity;
import com.epiis.sportmanager.infrastructure.persistence.entity.PartidoEntity;
import com.epiis.sportmanager.infrastructure.persistence.entity.ResultadoEnVivoEntity;
import com.epiis.sportmanager.infrastructure.persistence.entity.ResultadoOficialEntity;
import com.epiis.sportmanager.infrastructure.persistence.repository.CategoriaJpaRepository;
import com.epiis.sportmanager.infrastructure.persistence.repository.EquipoJpaRepository;
import com.epiis.sportmanager.infrastructure.persistence.repository.PartidoJpaRepository;
import com.epiis.sportmanager.infrastructure.persistence.repository.ResultadoEnVivoJpaRepository;
import com.epiis.sportmanager.infrastructure.persistence.repository.ResultadoOficialJpaRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Endpoints REST de consulta y gestion operativa del torneo
 * (categorias, equipos inscritos y programacion de partidos).
 */
@RestController
@RequestMapping("/api")
public class TorneoController {

    private final CategoriaJpaRepository categorias;
    private final EquipoJpaRepository equipos;
    private final PartidoJpaRepository partidos;
    private final ResultadoOficialJpaRepository resultadosOficiales;
    private final ResultadoEnVivoJpaRepository resultadosEnVivo;

    public TorneoController(
        CategoriaJpaRepository categorias,
        EquipoJpaRepository equipos,
        PartidoJpaRepository partidos,
        ResultadoOficialJpaRepository resultadosOficiales,
        ResultadoEnVivoJpaRepository resultadosEnVivo) {
        this.categorias = categorias;
        this.equipos = equipos;
        this.partidos = partidos;
        this.resultadosOficiales = resultadosOficiales;
        this.resultadosEnVivo = resultadosEnVivo;
    }

    @GetMapping("/categorias")
    public ResponseEntity<List<CategoriaResumen>> listarCategorias() {
        List<CategoriaResumen> lista = categorias.findAll().stream()
            .map(c -> new CategoriaResumen(
                c.getId(), c.getNombre(), c.getDeporte(),
                c.getMaximoEquipos(), c.getAbierta()))
            .toList();
        return ResponseEntity.ok(lista);
    }

    @PostMapping("/categorias")
    public ResponseEntity<CategoriaResumen> crearCategoria(
        @Valid @RequestBody CrearCategoriaRequest request) {
        Deporte deporte = Deporte.parse(request.deporte());
        CategoriaEntity entity = new CategoriaEntity(
            UUID.randomUUID(),
            request.nombre().trim(),
            deporte.name(),
            request.maximoEquipos(),
            true);
        categorias.save(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(new CategoriaResumen(
            entity.getId(), entity.getNombre(), entity.getDeporte(),
            entity.getMaximoEquipos(), entity.getAbierta()));
    }

    @GetMapping("/categorias/{categoriaId}/equipos")
    public ResponseEntity<List<EquipoResumen>> listarEquipos(@PathVariable UUID categoriaId) {
        List<EquipoResumen> lista = equipos.findByCategoriaIdOrderByNombreAsc(categoriaId).stream()
            .map(e -> new EquipoResumen(e.getId(), e.getCategoriaId(), e.getNombre(), e.getDelegado(), e.getActivo()))
            .toList();
        return ResponseEntity.ok(lista);
    }

    @PostMapping("/categorias/{categoriaId}/equipos")
    public ResponseEntity<EquipoResumen> inscribirEquipo(
        @PathVariable UUID categoriaId,
        @Valid @RequestBody InscribirEquipoRequest request) {
        CategoriaEntity categoria = categorias.findById(categoriaId)
            .orElseThrow(() -> new IllegalArgumentException("Categoria no encontrada: " + categoriaId));

        if (!Boolean.TRUE.equals(categoria.getAbierta())) {
            throw new IllegalStateException("La categoria esta cerrada para inscripciones.");
        }
        if (equipos.countByCategoriaId(categoriaId) >= categoria.getMaximoEquipos()) {
            throw new IllegalStateException("La categoria alcanzo su maximo de " + categoria.getMaximoEquipos() + " equipos.");
        }
        String nombre = request.nombre().trim();
        if (equipos.existsByCategoriaIdAndNombreIgnoreCase(categoriaId, nombre)) {
            throw new IllegalStateException("Ya existe un equipo llamado '" + nombre + "' en esta categoria.");
        }

        EquipoEntity entity = new EquipoEntity(
            UUID.randomUUID(),
            categoriaId,
            nombre,
            request.delegado().trim(),
            true);
        equipos.save(entity);

        return ResponseEntity.status(HttpStatus.CREATED).body(new EquipoResumen(
            entity.getId(), entity.getCategoriaId(), entity.getNombre(), entity.getDelegado(), entity.getActivo()));
    }

    @GetMapping("/categorias/{categoriaId}/partidos")
    public ResponseEntity<List<PartidoResumen>> listarPartidos(@PathVariable UUID categoriaId) {
        Map<UUID, String> nombresEquipos = equipos.findByCategoriaIdOrderByNombreAsc(categoriaId).stream()
            .collect(Collectors.toMap(EquipoEntity::getId, EquipoEntity::getNombre));

        List<PartidoResumen> lista = partidos.findByCategoriaIdOrderByProgramadoParaDesc(categoriaId).stream()
            .map(p -> {
                ResultadoOficialEntity oficial = resultadosOficiales.findByPartidoId(p.getId()).orElse(null);
                ResultadoEnVivoEntity vivo = resultadosEnVivo.findByPartidoId(p.getId()).orElse(null);

                int golesLocal = oficial != null ? oficial.getMarcadorLocal()
                    : (vivo != null ? vivo.getMarcadorLocal() : p.getMarcadorLocal());
                int golesVisitante = oficial != null ? oficial.getMarcadorVisitante()
                    : (vivo != null ? vivo.getMarcadorVisitante() : p.getMarcadorVisitante());

                return new PartidoResumen(
                    p.getId(),
                    p.getCategoriaId(),
                    p.getDeporte(),
                    p.getEquipoLocalId(),
                    nombresEquipos.getOrDefault(p.getEquipoLocalId(), "Local"),
                    p.getEquipoVisitanteId(),
                    nombresEquipos.getOrDefault(p.getEquipoVisitanteId(), "Visitante"),
                    p.getProgramadoPara(),
                    oficial != null ? "FINALIZADO" : (vivo != null ? "EN_CURSO" : p.getEstado()),
                    golesLocal,
                    golesVisitante,
                    oficial != null,
                    vivo != null);
            })
            .toList();

        return ResponseEntity.ok(lista);
    }

    @PostMapping("/partidos")
    public ResponseEntity<PartidoResumen> programarPartido(
        @Valid @RequestBody ProgramarPartidoRequest request) {
        if (request.equipoLocalId().equals(request.equipoVisitanteId())) {
            throw new IllegalArgumentException("El equipo local y visitante deben ser distintos.");
        }
        CategoriaEntity categoria = categorias.findById(request.categoriaId())
            .orElseThrow(() -> new IllegalArgumentException("Categoria no encontrada: " + request.categoriaId()));
        EquipoEntity local = equipos.findById(request.equipoLocalId())
            .orElseThrow(() -> new IllegalArgumentException("Equipo local no encontrado"));
        EquipoEntity visitante = equipos.findById(request.equipoVisitanteId())
            .orElseThrow(() -> new IllegalArgumentException("Equipo visitante no encontrado"));

        PartidoEntity entity = new PartidoEntity();
        entity.setId(UUID.randomUUID());
        entity.setCategoriaId(categoria.getId());
        entity.setDeporte(categoria.getDeporte());
        entity.setEquipoLocalId(local.getId());
        entity.setEquipoVisitanteId(visitante.getId());
        entity.setProgramadoPara(request.programadoPara() != null ? request.programadoPara() : Instant.now());
        entity.setEstado("PROGRAMADO");
        entity.setMarcadorLocal(0);
        entity.setMarcadorVisitante(0);
        partidos.save(entity);

        return ResponseEntity.status(HttpStatus.CREATED).body(new PartidoResumen(
            entity.getId(), entity.getCategoriaId(), entity.getDeporte(),
            local.getId(), local.getNombre(),
            visitante.getId(), visitante.getNombre(),
            entity.getProgramadoPara(), entity.getEstado(),
            0, 0, false, false));
    }

    public record CategoriaResumen(UUID id, String nombre, String deporte, Integer maximoEquipos, Boolean abierta) {}
    public record EquipoResumen(UUID id, UUID categoriaId, String nombre, String delegado, Boolean activo) {}
    public record PartidoResumen(
        UUID id, UUID categoriaId, String deporte,
        UUID equipoLocalId, String nombreLocal,
        UUID equipoVisitanteId, String nombreVisitante,
        Instant programadoPara, String estado,
        int marcadorLocal, int marcadorVisitante,
        boolean resultadoOficialPublicado, boolean enVivoActivo) {}

    public record CrearCategoriaRequest(
        @NotBlank(message = "nombre es obligatorio") String nombre,
        @NotBlank(message = "deporte es obligatorio") String deporte,
        @NotNull @Min(value = 2, message = "maximoEquipos debe ser al menos 2") Integer maximoEquipos) {}

    public record InscribirEquipoRequest(
        @NotBlank(message = "nombre es obligatorio") String nombre,
        @NotBlank(message = "delegado es obligatorio") String delegado) {}

    public record ProgramarPartidoRequest(
        @NotNull(message = "categoriaId es obligatorio") UUID categoriaId,
        @NotNull(message = "equipoLocalId es obligatorio") UUID equipoLocalId,
        @NotNull(message = "equipoVisitanteId es obligatorio") UUID equipoVisitanteId,
        Instant programadoPara) {}
}
