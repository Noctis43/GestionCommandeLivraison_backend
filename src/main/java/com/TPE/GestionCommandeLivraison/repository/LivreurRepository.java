package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.Livreur;
import com.TPE.GestionCommandeLivraison.enumeration.StatutLivreur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LivreurRepository extends JpaRepository<Livreur, Long> {

    List<Livreur> findByStatut(StatutLivreur statut);

    List<Livreur> findByZoneId(Long zoneId);

    List<Livreur> findByStatutAndZoneId(StatutLivreur statut, Long zoneId);
}
