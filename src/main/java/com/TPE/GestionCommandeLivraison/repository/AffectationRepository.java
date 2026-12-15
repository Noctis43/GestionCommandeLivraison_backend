package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.Affectation;
import com.TPE.GestionCommandeLivraison.enumeration.StatutAffectation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AffectationRepository extends JpaRepository<Affectation, Long> {

    List<Affectation> findByCommandeId(Long commandeId);

    List<Affectation> findByLivreurId(Long livreurId);

    Optional<Affectation> findByCommandeIdAndStatutIn(Long commandeId, Collection<StatutAffectation> statuts);
}
