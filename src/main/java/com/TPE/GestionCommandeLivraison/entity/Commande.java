package com.TPE.GestionCommandeLivraison.entity;

import com.TPE.GestionCommandeLivraison.enumeration.PrioriteCommande;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "commande")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String numero;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    private LocalDateTime datePrevue;

    @Column(nullable = false)
    private double poidsTotal;

    @Column(nullable = false)
    private double volumeTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PrioriteCommande priorite;

    private double distanceKm;

    private double prix;

    @Column(columnDefinition = "DOUBLE PRECISION DEFAULT 0.0")
    @Builder.Default
    private double prixTransport = 0.0;

    @Column(columnDefinition = "DOUBLE PRECISION DEFAULT 0.0")
    @Builder.Default
    private double prixProduits = 0.0;

    @Column(nullable = false, columnDefinition = "INTEGER DEFAULT 0")
    @Builder.Default
    private int nombreTentatives = 0;

    @Column(length = 10)
    private String codeConfirmationLivraison;

    @Column(length = 30)
    private String referenceSignature;

    @Version
    private Long version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutCommande statut;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "adresse_enlevement_id")
    private Adresse adresseEnlevement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "adresse_livraison_id", nullable = false)
    private Adresse adresseLivraison;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zone_id")
    private Zone zone;

    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<Colis> colis = new ArrayList<>();

    @OneToMany(mappedBy = "commande", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<Affectation> affectations = new ArrayList<>();

    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<HistoriqueStatut> historiqueStatuts = new ArrayList<>();

    @OneToMany(mappedBy = "commande", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<Incident> incidents = new ArrayList<>();

    @OneToOne(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private PreuveLivraison preuveLivraison;

    @OneToOne(mappedBy = "commandeLivraisonGeneree", fetch = FetchType.LAZY)
    private LivraisonTextile livraisonTextileSource;
}
