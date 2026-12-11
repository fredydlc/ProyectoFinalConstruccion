package com.epiis.sportmanager.infrastructure.web;

import com.epiis.sportmanager.application.dto.CalcularTablaPosicionesQuery;
import com.epiis.sportmanager.application.dto.TablaPosicionesDTO;
import com.epiis.sportmanager.application.ports.in.CalcularTablaPosicionesUseCase;
import com.epiis.sportmanager.domain.model.valueobjects.CategoriaId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST Controller para el caso de uso {@code CalcularTablaPosiciones}.
 *
 * <p>Endpoint: GET /api/categorias/{id}/tabla?deporte=FUTBOL (Cap. III
 * §3.4 - RBAC: permitAll para consulta publica).</p>
 *
 * <p>El parametro {@code deporte} es obligatorio para seleccionar la
 * regla de puntuacion a aplicar; la categoria debe coincidir con el
 * deporte indicado.</p>
 */
@RestController
@RequestMapping("/api/categorias")
public class TablaPosicionesController {

    private final CalcularTablaPosicionesUseCase useCase;

    public TablaPosicionesController(CalcularTablaPosicionesUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping("/{categoriaId}/tabla")
    public ResponseEntity<TablaPosicionesDTO> calcular(
        @PathVariable UUID categoriaId,
        @org.springframework.web.bind.annotation.RequestParam String deporte) {
        CalcularTablaPosicionesQuery query = new CalcularTablaPosicionesQuery(
            CategoriaId.de(categoriaId),
            Deporte.parse(deporte));
        TablaPosicionesDTO dto = useCase.ejecutar(query);
        return ResponseEntity.ok(dto);
    }
}
