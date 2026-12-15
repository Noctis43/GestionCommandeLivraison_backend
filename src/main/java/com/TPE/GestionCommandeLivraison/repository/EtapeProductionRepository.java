package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.EtapeProduction;
import com.TPE.GestionCommandeLivraison.enumeration.TypeEtape;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EtapeProductionRepository extends JpaRepository<EtapeProduction, Long> {

    List<EtapeProduction> findByCommandeTextileIdOrderByOrdre(Long commandeTextileId);

    Optional<EtapeProduction> findByCommandeTextileIdAndType(Long commandeTextileId, TypeEtape type);

    List<EtapeProduction> findByResponsableId(Long responsableId);
}
