package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.LigneCommande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LigneCommandeRepository extends JpaRepository<LigneCommande, Long> {
}
