package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.CommandeTextile;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommandeTextile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface CommandeTextileRepository extends JpaRepository<CommandeTextile, Long> {

    Page<CommandeTextile> findByClientId(Long clientId, Pageable pageable);

    @Query("SELECT c FROM CommandeTextile c WHERE (CAST(:statut AS string) IS NULL OR c.statut = :statut) AND " +
           "(CAST(:search AS string) IS NULL OR CAST(:search AS string) = '' OR " +
           "LOWER(c.numero) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR " +
           "LOWER(c.client.nom) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR " +
           "LOWER(c.client.prenom) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR " +
           "LOWER(c.client.raisonSociale) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))")
    Page<CommandeTextile> findAllFiltered(@Param("statut") StatutCommandeTextile statut,
                                          @Param("search") String search,
                                          Pageable pageable);

    @Query("SELECT c FROM CommandeTextile c WHERE c.dateLivraisonPrevue < :aujourdHui AND c.statut NOT IN (:statutsTerminaux) " +
           "ORDER BY CASE c.priorite " +
           "WHEN com.TPE.GestionCommandeLivraison.enumeration.Priorite.TRES_URGENTE THEN 1 " +
           "WHEN com.TPE.GestionCommandeLivraison.enumeration.Priorite.URGENTE THEN 2 " +
           "ELSE 3 END")
    Page<CommandeTextile> findDelayed(@Param("aujourdHui") LocalDate aujourdHui,
                                      @Param("statutsTerminaux") List<StatutCommandeTextile> statutsTerminaux,
                                      Pageable pageable);

    @Query("SELECT c FROM CommandeTextile c WHERE c.statut = :statut " +
           "ORDER BY CASE c.priorite " +
           "WHEN com.TPE.GestionCommandeLivraison.enumeration.Priorite.TRES_URGENTE THEN 1 " +
           "WHEN com.TPE.GestionCommandeLivraison.enumeration.Priorite.URGENTE THEN 2 " +
           "ELSE 3 END, c.dateLivraisonPrevue ASC")
    Page<CommandeTextile> findQueueByStatut(@Param("statut") StatutCommandeTextile statut, Pageable pageable);

    @Query("SELECT c FROM CommandeTextile c WHERE c.statut = com.TPE.GestionCommandeLivraison.enumeration.StatutCommandeTextile.PRETE_LIVRAISON AND c.livraisonTextile IS NULL " +
           "ORDER BY CASE c.priorite " +
           "WHEN com.TPE.GestionCommandeLivraison.enumeration.Priorite.TRES_URGENTE THEN 1 " +
           "WHEN com.TPE.GestionCommandeLivraison.enumeration.Priorite.URGENTE THEN 2 " +
           "ELSE 3 END, c.dateLivraisonPrevue ASC")
    Page<CommandeTextile> findPendingShipments(Pageable pageable);

    @Query("SELECT COUNT(c) FROM CommandeTextile c WHERE c.dateCommande BETWEEN :debut AND :fin")
    long countByDateCommandeBetween(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

    @Query("SELECT COALESCE(SUM(c.montantTotal), 0) FROM CommandeTextile c WHERE c.dateCommande BETWEEN :debut AND :fin")
    BigDecimal sumMontantTotalByDateCommandeBetween(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

    @Query("SELECT COUNT(c) FROM CommandeTextile c WHERE c.dateCommande BETWEEN :debut AND :fin AND c.dateLivraisonPrevue < COALESCE(c.dateLivraisonReelle, CURRENT_DATE)")
    long countEnRetardByDateCommandeBetween(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);
}
