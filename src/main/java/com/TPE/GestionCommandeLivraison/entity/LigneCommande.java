package com.TPE.GestionCommandeLivraison.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ligne_commande")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class LigneCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false)
    private int quantiteCommandee;

    @Column(length = 50)
    private String taille;

    @Column(length = 50)
    private String couleur;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal prixUnitaire;

    @Column(nullable = false)
    @Builder.Default
    private int quantiteProduite = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_textile_id", nullable = false)
    private CommandeTextile commandeTextile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produit_id", nullable = false)
    private Produit produit;

    @OneToMany(mappedBy = "ligneCommande", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<QuantiteEtape> quantitesEtapes = new ArrayList<>();

    @OneToMany(mappedBy = "ligneCommande", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<Colis> colisEmballes = new ArrayList<>();
}
