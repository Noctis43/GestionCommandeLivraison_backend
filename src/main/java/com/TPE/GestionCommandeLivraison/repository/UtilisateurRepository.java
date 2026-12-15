package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.Utilisateur;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);

    Page<Utilisateur> findByActif(boolean actif, Pageable pageable);

    @Query("SELECT u FROM Utilisateur u WHERE " +
           "(CAST(:search AS string) IS NULL OR CAST(:search AS string) = '' OR " +
           "LOWER(u.nom) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR " +
           "LOWER(u.prenom) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))) AND " +
           "(CAST(:actif AS string) IS NULL OR u.actif = :actif)")
    Page<Utilisateur> searchUsers(@Param("search") String search,
                                  @Param("actif") Boolean actif,
                                  Pageable pageable);
}
