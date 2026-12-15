package com.TPE.GestionCommandeLivraison.entity;

import com.TPE.GestionCommandeLivraison.enumeration.Priorite;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommandeTextile;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "commande_textile")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CommandeTextile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String numero;

    @Column(nullable = false)
    private LocalDate dateCommande;

    @Column(nullable = false)
    private LocalDate dateLivraisonPrevue;

    private LocalDate dateLivraisonReelle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Priorite priorite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutCommandeTextile statut;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montantTotal;

    @Column(nullable = false, columnDefinition = "INTEGER DEFAULT 0")
    @Builder.Default
    private int nombreReprises = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @OneToMany(mappedBy = "commandeTextile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<LigneCommande> lignesCommande = new ArrayList<>();

    @OneToMany(mappedBy = "commandeTextile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<EtapeProduction> etapesProduction = new ArrayList<>();

    @OneToOne(mappedBy = "commandeTextile", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private ControleQualite controleQualite;

    @OneToOne(mappedBy = "commandeTextile", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private LivraisonTextile livraisonTextile;

    public boolean estEnRetard() {
        if (statut == StatutCommandeTextile.LIVREE || statut == StatutCommandeTextile.ANNULEE) {
            return false;
        }
        return dateLivraisonPrevue != null && dateLivraisonPrevue.isBefore(LocalDate.now());
    }
}
