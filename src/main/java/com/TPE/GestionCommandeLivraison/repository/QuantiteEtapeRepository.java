package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.QuantiteEtape;
import com.TPE.GestionCommandeLivraison.enumeration.TypeEtape;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuantiteEtapeRepository extends JpaRepository<QuantiteEtape, Long> {

    List<QuantiteEtape> findByEtapeProductionIdOrderByDateEnregistrementDesc(Long etapeProductionId);

    Optional<QuantiteEtape> findTopByLigneCommandeIdAndEtapeProduction_TypeOrderByDateEnregistrementDesc(Long ligneCommandeId, TypeEtape type);

    List<QuantiteEtape> findByLigneCommandeIdAndEtapeProduction_TypeOrderByDateEnregistrementDesc(Long ligneCommandeId, TypeEtape type);
}
