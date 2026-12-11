package com.epiis.sportmanager.infrastructure.persistence.repository;

import com.epiis.sportmanager.infrastructure.persistence.entity.PosicionEntity;
import com.epiis.sportmanager.infrastructure.persistence.entity.PosicionEntity.Pk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PosicionJpaRepository extends JpaRepository<PosicionEntity, Pk> {

    Optional<PosicionEntity> findByEquipoIdAndCategoriaId(UUID equipoId, UUID categoriaId);

    List<PosicionEntity> findByCategoriaId(UUID categoriaId);
}
