package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.ControleQualite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ControleQualiteRepository extends JpaRepository<ControleQualite, Long> {

    Optional<ControleQualite> findByCommandeTextileId(Long commandeTextileId);

    @Query("SELECT COUNT(cq) FROM ControleQualite cq WHERE cq.resultat IS NOT NULL")
    long countCompletedControls();

    @Query("SELECT COUNT(cq) FROM ControleQualite cq WHERE cq.resultat = 'CONFORME'")
    long countConformeControls();
}
