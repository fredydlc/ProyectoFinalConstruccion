package com.epiis.sportmanager.infrastructure.persistence.adapter;

import com.epiis.sportmanager.application.ports.out.RepositorioPosiciones;
import com.epiis.sportmanager.domain.model.aggregates.Posicion;
import com.epiis.sportmanager.domain.model.valueobjects.CategoriaId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.EquipoId;
import com.epiis.sportmanager.domain.model.valueobjects.Version;
import com.epiis.sportmanager.infrastructure.persistence.entity.PosicionEntity;
import com.epiis.sportmanager.infrastructure.persistence.repository.PosicionJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component
public class PosicionRepositoryAdapter implements RepositorioPosiciones {

    private final PosicionJpaRepository jpa;

    public PosicionRepositoryAdapter(PosicionJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    @Transactional
    public void guardar(Posicion posicion) {
        PosicionEntity.Pk pk = new PosicionEntity.Pk(
            posicion.equipoId().valor(),
            posicion.categoriaId().valor());
        PosicionEntity entity = jpa.findById(pk)
            .orElseGet(() -> {
                PosicionEntity e = new PosicionEntity();
                e.setEquipoId(posicion.equipoId().valor());
                e.setCategoriaId(posicion.categoriaId().valor());
                e.setDeporte(posicion.deporte().name());
                return e;
            });
        entity.setDeporte(posicion.deporte().name());
        entity.setPartidosJugados(posicion.partidosJugados());
        entity.setPartidosGanados(posicion.partidosGanados());
        entity.setPartidosEmpatados(posicion.partidosEmpatados());
        entity.setPartidosPerdidos(posicion.partidosPerdidos());
        entity.setPuntosAFavor(posicion.puntosAFavor());
        entity.setPuntosEnContra(posicion.puntosEnContra());
        entity.setPuntosTabla(posicion.puntosTabla());
        entity.setVersion(posicion.version().valor());
        jpa.save(entity);
    }

    @Override
    public Optional<Posicion> buscar(CategoriaId categoriaId, EquipoId equipoId) {
        return jpa.findByEquipoIdAndCategoriaId(equipoId.valor(), categoriaId.valor())
            .map(this::aDominio);
    }

    @Override
    public List<Posicion> listarPorCategoria(CategoriaId categoriaId) {
        return jpa.findByCategoriaId(categoriaId.valor()).stream()
            .map(this::aDominio)
            .sorted(Comparator.comparingInt(Posicion::puntosTabla).reversed()
                .thenComparing(Comparator.comparingInt(Posicion::diferenciaPuntos).reversed())
                .thenComparing(Comparator.comparingInt(Posicion::partidosGanados).reversed()))
            .toList();
    }

    private Posicion aDominio(PosicionEntity e) {
        return Posicion.reconstruir(
            EquipoId.de(e.getEquipoId()),
            CategoriaId.de(e.getCategoriaId()),
            Deporte.valueOf(e.getDeporte()),
            e.getPartidosJugados(),
            e.getPartidosGanados(),
            e.getPartidosEmpatados(),
            e.getPartidosPerdidos(),
            e.getPuntosAFavor(),
            e.getPuntosEnContra(),
            e.getPuntosTabla(),
            new Version(e.getVersion()));
    }
}
