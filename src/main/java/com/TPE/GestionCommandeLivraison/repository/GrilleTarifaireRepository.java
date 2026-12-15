package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.GrilleTarifaire;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GrilleTarifaireRepository extends JpaRepository<GrilleTarifaire, Long> {

    @Query("SELECT g FROM GrilleTarifaire g WHERE g.zone.id = :zoneId AND g.active = true")
    Optional<GrilleTarifaire> findByZoneIdAndActiveTrue(@Param("zoneId") Long zoneId);

    Optional<GrilleTarifaire> findFirstByZoneIdAndActiveTrueOrderByDateEffectiveDesc(Long zoneId);

    Optional<GrilleTarifaire> findFirstByZoneIsNullAndActiveTrueOrderByDateEffectiveDesc();

    @Query("SELECT g FROM GrilleTarifaire g WHERE (:zoneId IS NULL AND g.zone IS NULL) OR (g.zone.id = :zoneId)")
    List<GrilleTarifaire> findByZoneId(@Param("zoneId") Long zoneId);

    Page<GrilleTarifaire> findAll(Pageable pageable);
}
