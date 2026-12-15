package com.TPE.GestionCommandeLivraison.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "quantite_etape")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"etapeProduction", "ligneCommande"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class QuantiteEtape {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false)
    private int quantiteTraitee;

    @Column(nullable = false)
    private LocalDateTime dateEnregistrement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etape_production_id", nullable = false)
    private EtapeProduction etapeProduction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ligne_commande_id", nullable = false)
    private LigneCommande ligneCommande;
}
