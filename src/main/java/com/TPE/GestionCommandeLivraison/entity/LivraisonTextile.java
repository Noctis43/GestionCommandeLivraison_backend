package com.TPE.GestionCommandeLivraison.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Entity
@Table(name = "livraison_textile")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString(exclude = {"commandeTextile", "commandeLivraisonGeneree"})
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class LivraisonTextile extends EtapeWorkflow {

    @Column(nullable = false, length = 255)
    private String adresseLivraison;

    @Column(length = 100)
    private String transporteur;

    @Column(length = 100)
    private String modeLivraison;

    private LocalDateTime dateLivraisonEffective;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_textile_id", nullable = false, unique = true)
    private CommandeTextile commandeTextile;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_id")
    private Commande commandeLivraisonGeneree;
}
