package com.epiis.sportmanager.infrastructure.persistence.repository;

import com.epiis.sportmanager.infrastructure.persistence.entity.ResultadoOficialEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ResultadoOficialJpaRepository extends JpaRepository<ResultadoOficialEntity, UUID> {

    Optional<ResultadoOficialEntity> findByPartidoId(UUID partidoId);

    boolean existsByPartidoId(UUID partidoId);
}
