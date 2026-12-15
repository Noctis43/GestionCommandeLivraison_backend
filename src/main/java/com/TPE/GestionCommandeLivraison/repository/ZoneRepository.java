package com.TPE.GestionCommandeLivraison.repository;

import com.TPE.GestionCommandeLivraison.entity.Zone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ZoneRepository extends JpaRepository<Zone, Long> {

    /**
     * Recherche la première zone dont la liste de codes postaux contient le code postal fourni.
     *
     * @param codePostal le code postal recherché
     * @return un Optional contenant la Zone si trouvée
     */
    Optional<Zone> findFirstByCodesPostauxContaining(String codePostal);
}
