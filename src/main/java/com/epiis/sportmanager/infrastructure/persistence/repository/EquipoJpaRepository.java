package com.epiis.sportmanager.infrastructure.persistence.repository;

import com.epiis.sportmanager.infrastructure.persistence.entity.EquipoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EquipoJpaRepository extends JpaRepository<EquipoEntity, UUID> {

    List<EquipoEntity> findByCategoriaIdOrderByNombreAsc(UUID categoriaId);

    boolean existsByCategoriaIdAndNombreIgnoreCase(UUID categoriaId, String nombre);

    long countByCategoriaId(UUID categoriaId);
}
