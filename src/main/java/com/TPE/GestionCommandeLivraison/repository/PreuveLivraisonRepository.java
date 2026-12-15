package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.PreuveLivraison;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PreuveLivraisonRepository extends JpaRepository<PreuveLivraison, Long> {

    Optional<PreuveLivraison> findByCommandeId(Long commandeId);
}
