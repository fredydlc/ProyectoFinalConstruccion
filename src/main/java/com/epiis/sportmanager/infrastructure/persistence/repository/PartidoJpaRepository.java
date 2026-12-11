package com.epiis.sportmanager.infrastructure.persistence.repository;

import com.epiis.sportmanager.infrastructure.persistence.entity.PartidoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PartidoJpaRepository extends JpaRepository<PartidoEntity, UUID> {

    List<PartidoEntity> findByCategoriaIdAndEstado(UUID categoriaId, String estado);

    List<PartidoEntity> findByCategoriaIdOrderByProgramadoParaDesc(UUID categoriaId);
}
