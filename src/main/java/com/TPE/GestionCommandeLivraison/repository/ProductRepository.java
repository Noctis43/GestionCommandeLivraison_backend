package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.Produit;
import com.TPE.GestionCommandeLivraison.enumeration.TypeProduit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Produit, Long> {

    Page<Produit> findByType(TypeProduit type, Pageable pageable);

    boolean existsByCode(String code);

    @Query("SELECT p FROM Produit p WHERE " +
           "(CAST(:search AS string) IS NULL OR CAST(:search AS string) = '' OR " +
           "LOWER(p.nom) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR " +
           "LOWER(p.code) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR " +
           "LOWER(p.categorie) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))) AND " +
           "(CAST(:type AS string) IS NULL OR p.type = :type)")
    Page<Produit> searchProducts(@Param("search") String search,
                                 @Param("type") TypeProduit type,
                                 Pageable pageable);
}
