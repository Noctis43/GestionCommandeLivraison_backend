package com.TPE.GestionCommandeLivraison.entity;

import com.TPE.GestionCommandeLivraison.enumeration.TypeProduit;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "produit")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(length = 2000)
    private String description;

    @Column(length = 100)
    private String categorie;

    @Column(length = 100)
    private String matiere;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal prixUnitaireBase;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeProduit type;

    @Column(nullable = false)
    private int quantiteStock;

    @Column(nullable = false, columnDefinition = "DOUBLE PRECISION DEFAULT 0.5")
    @Builder.Default
    private Double poidsUnitaireKg = 0.5;

    @Column(nullable = false, columnDefinition = "DOUBLE PRECISION DEFAULT 0.01")
    @Builder.Default
    private Double volumeUnitaireM3 = 0.01;

    @Column(nullable = false, columnDefinition = "INTEGER DEFAULT 5")
    @Builder.Default
    private int minutesCoupeParPiece = 5;

    @Column(nullable = false, columnDefinition = "INTEGER DEFAULT 15")
    @Builder.Default
    private int minutesCoutureParPiece = 15;

    @Column(nullable = false, columnDefinition = "INTEGER DEFAULT 10")
    @Builder.Default
    private int minutesFinitionParPiece = 10;

    @OneToMany(mappedBy = "produit", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<Colis> colisGeneresDirectement = new ArrayList<>();

    @OneToMany(mappedBy = "produit", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<LigneCommande> lignesCommande = new ArrayList<>();

    public boolean estDisponibleImmediatement() {
        return type == TypeProduit.EN_STOCK && quantiteStock > 0;
    }
}
