package com.epiis.sportmanager.infrastructure.persistence.adapter;

import com.epiis.sportmanager.application.ports.out.RepositorioPartidos;
import com.epiis.sportmanager.domain.model.aggregates.Partido;
import com.epiis.sportmanager.domain.model.valueobjects.CategoriaId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.EquipoId;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import com.epiis.sportmanager.infrastructure.persistence.entity.PartidoEntity;
import com.epiis.sportmanager.infrastructure.persistence.repository.PartidoJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
public class PartidoRepositoryAdapter implements RepositorioPartidos {

    private final PartidoJpaRepository jpa;

    public PartidoRepositoryAdapter(PartidoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<Partido> buscarPorId(PartidoId id) {
        return jpa.findById(id.valor()).map(this::aDominio);
    }

    @Override
    public List<Partido> listarFinalizadosPorCategoria(CategoriaId categoriaId) {
        return jpa.findByCategoriaIdAndEstado(categoriaId.valor(), "FINALIZADO").stream()
            .map(this::aDominio)
            .toList();
    }

    @Override
    @Transactional
    public void guardar(Partido partido) {
        PartidoEntity entity = jpa.findById(partido.id().valor())
            .orElseGet(() -> {
                PartidoEntity e = new PartidoEntity();
                e.setId(partido.id().valor());
                return e;
            });
        entity.setEquipoLocalId(partido.equipoLocal().valor());
        entity.setEquipoVisitanteId(partido.equipoVisitante().valor());
        entity.setCategoriaId(partido.categoriaId().valor());
        entity.setDeporte(partido.deporte().name());
        entity.setProgramadoPara(partido.programadoPara());
        entity.setEstado(partido.estado().name());
        entity.setMarcadorLocal(partido.marcadorActual().golesLocal());
        entity.setMarcadorVisitante(partido.marcadorActual().golesVisitante());
        jpa.save(entity);
    }

    private Partido aDominio(PartidoEntity e) {
        Partido partido = new Partido(
            PartidoId.de(e.getId()),
            EquipoId.de(e.getEquipoLocalId()),
            EquipoId.de(e.getEquipoVisitanteId()),
            CategoriaId.de(e.getCategoriaId()),
            Deporte.valueOf(e.getDeporte()),
            e.getProgramadoPara());
        // Restaurar estado y marcador
        switch (e.getEstado()) {
            case "EN_CURSO" -> partido.iniciar();
            case "FINALIZADO" -> {
                partido.iniciar();
                partido.actualizarMarcador(new Marcador(e.getMarcadorLocal(), e.getMarcadorVisitante()));
                partido.finalizar();
            }
            case "SUSPENDIDO" -> partido.suspender();
            default -> { /* PROGRAMADO */ }
        }
        return partido;
    }
}
