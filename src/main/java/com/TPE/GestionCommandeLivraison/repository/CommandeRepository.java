package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.Commande;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CommandeRepository extends JpaRepository<Commande, Long> {

    Page<Commande> findByClientId(Long clientId, Pageable pageable);

    Page<Commande> findByStatut(StatutCommande statut, Pageable pageable);

    Page<Commande> findByZoneId(Long zoneId, Pageable pageable);

    Page<Commande> findByStatutAndZoneId(StatutCommande statut, Long zoneId, Pageable pageable);

    @Query("SELECT COUNT(c) FROM Commande c WHERE c.dateCreation BETWEEN :debut AND :fin")
    long countByDateCreationBetween(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);

    @Query("SELECT COUNT(c) FROM Commande c WHERE c.dateCreation BETWEEN :debut AND :fin AND c.statut = :statut")
    long countByDateCreationBetweenAndStatut(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin, @Param("statut") StatutCommande statut);

    @Query("SELECT COALESCE(SUM(c.prix), 0) FROM Commande c WHERE c.dateCreation BETWEEN :debut AND :fin")
    double sumPrixByDateCreationBetween(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);

    @Query("SELECT COALESCE(SUM(c.distanceKm), 0) FROM Commande c WHERE c.dateCreation BETWEEN :debut AND :fin")
    double sumDistanceKmByDateCreationBetween(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);

    @Query("SELECT COUNT(c) FROM Commande c WHERE c.dateCreation BETWEEN :debut AND :fin " +
           "AND (:zoneId IS NULL OR (c.zone IS NOT NULL AND c.zone.id = :zoneId)) " +
           "AND (:livreurId IS NULL OR EXISTS (SELECT a FROM Affectation a WHERE a.commande = c AND a.livreur.id = :livreurId AND a.statut = 'CONFIRMEE'))")
    long countDeliveryFiltered(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin, @Param("livreurId") Long livreurId, @Param("zoneId") Long zoneId);

    @Query("SELECT COUNT(c) FROM Commande c WHERE c.dateCreation BETWEEN :debut AND :fin " +
           "AND c.statut = :statut " +
           "AND (:zoneId IS NULL OR (c.zone IS NOT NULL AND c.zone.id = :zoneId)) " +
           "AND (:livreurId IS NULL OR EXISTS (SELECT a FROM Affectation a WHERE a.commande = c AND a.livreur.id = :livreurId AND a.statut = 'CONFIRMEE'))")
    long countDeliveryFilteredByStatut(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin, @Param("statut") StatutCommande statut, @Param("livreurId") Long livreurId, @Param("zoneId") Long zoneId);

    @Query("SELECT COALESCE(SUM(c.distanceKm), 0) FROM Commande c WHERE c.dateCreation BETWEEN :debut AND :fin AND c.statut = 'LIVREE' " +
           "AND (:zoneId IS NULL OR (c.zone IS NOT NULL AND c.zone.id = :zoneId)) " +
           "AND (:livreurId IS NULL OR EXISTS (SELECT a FROM Affectation a WHERE a.commande = c AND a.livreur.id = :livreurId AND a.statut = 'CONFIRMEE'))")
    double sumDistanceKmDeliveredFiltered(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin, @Param("livreurId") Long livreurId, @Param("zoneId") Long zoneId);

    @Query("SELECT COALESCE(SUM(c.prix), 0) FROM Commande c WHERE c.dateCreation BETWEEN :debut AND :fin AND c.statut = 'LIVREE' " +
           "AND (:zoneId IS NULL OR (c.zone IS NOT NULL AND c.zone.id = :zoneId)) " +
           "AND (:livreurId IS NULL OR EXISTS (SELECT a FROM Affectation a WHERE a.commande = c AND a.livreur.id = :livreurId AND a.statut = 'CONFIRMEE'))")
    double sumPrixDeliveredFiltered(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin, @Param("livreurId") Long livreurId, @Param("zoneId") Long zoneId);

    @Query("SELECT c FROM Commande c WHERE c.dateCreation BETWEEN :debut AND :fin AND c.statut = 'LIVREE' " +
           "AND (:zoneId IS NULL OR (c.zone IS NOT NULL AND c.zone.id = :zoneId)) " +
           "AND (:livreurId IS NULL OR EXISTS (SELECT a FROM Affectation a WHERE a.commande = c AND a.livreur.id = :livreurId AND a.statut = 'CONFIRMEE'))")
    List<Commande> findDeliveredOrdersFiltered(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin, @Param("livreurId") Long livreurId, @Param("zoneId") Long zoneId);

    @Query("SELECT COUNT(c) FROM Commande c JOIN c.affectations a WHERE a.livreur.id = :livreurId AND a.statut = 'CONFIRMEE'")
    long countTotalAssignedToDeliverer(@Param("livreurId") Long livreurId);

    @Query("SELECT COUNT(c) FROM Commande c JOIN c.affectations a WHERE a.livreur.id = :livreurId AND a.statut = 'CONFIRMEE' AND c.statut = 'LIVREE'")
    long countDeliveredByDeliverer(@Param("livreurId") Long livreurId);

    @Query("SELECT COALESCE(SUM(c.distanceKm), 0) FROM Commande c JOIN c.affectations a WHERE a.livreur.id = :livreurId AND a.statut = 'CONFIRMEE' AND c.statut = 'LIVREE'")
    double sumDistanceKmByDeliverer(@Param("livreurId") Long livreurId);
}
