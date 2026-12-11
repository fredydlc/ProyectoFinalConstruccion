package com.epiis.sportmanager.infrastructure.persistence.repository;

import com.epiis.sportmanager.infrastructure.persistence.entity.ResultadoEnVivoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ResultadoEnVivoJpaRepository extends JpaRepository<ResultadoEnVivoEntity, UUID> {

    Optional<ResultadoEnVivoEntity> findByPartidoId(UUID partidoId);

    void deleteByPartidoId(UUID partidoId);
}
