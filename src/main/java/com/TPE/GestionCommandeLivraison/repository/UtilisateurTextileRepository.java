package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.UtilisateurTextile;
import com.TPE.GestionCommandeLivraison.enumeration.RoleUtilisateur;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UtilisateurTextileRepository extends JpaRepository<UtilisateurTextile, Long> {

    Page<UtilisateurTextile> findByRole(RoleUtilisateur role, Pageable pageable);

    List<UtilisateurTextile> findByRole(RoleUtilisateur role);
}
