package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.HistoriqueStatut;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface HistoriqueStatutRepository extends JpaRepository<HistoriqueStatut, Long> {

    @Query("SELECT h FROM HistoriqueStatut h WHERE " +
           "(CAST(:debut AS string) IS NULL OR h.dateChangement >= :debut) AND " +
           "(CAST(:fin AS string) IS NULL OR h.dateChangement <= :fin) AND " +
           "(CAST(:acteur AS string) IS NULL OR CAST(:acteur AS string) = '' OR LOWER(h.acteur) LIKE LOWER(CONCAT('%', CAST(:acteur AS string), '%')))")
    Page<HistoriqueStatut> findByFilters(@Param("debut") LocalDateTime debut,
                                         @Param("fin") LocalDateTime fin,
                                         @Param("acteur") String acteur,
                                         Pageable pageable);
}
