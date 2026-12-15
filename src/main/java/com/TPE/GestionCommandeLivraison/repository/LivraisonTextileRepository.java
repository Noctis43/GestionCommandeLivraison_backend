package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.LivraisonTextile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LivraisonTextileRepository extends JpaRepository<LivraisonTextile, Long> {

    Optional<LivraisonTextile> findByCommandeTextileId(Long commandeTextileId);
}
