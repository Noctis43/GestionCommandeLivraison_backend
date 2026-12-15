package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.Incident;
import com.TPE.GestionCommandeLivraison.enumeration.StatutIncident;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {

    Page<Incident> findByStatut(StatutIncident statut, Pageable pageable);

    List<Incident> findByCommandeId(Long commandeId);

    List<Incident> findByLivreurId(Long livreurId);
}
