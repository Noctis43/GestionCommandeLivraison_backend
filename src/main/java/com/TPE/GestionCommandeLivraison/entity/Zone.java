package com.TPE.GestionCommandeLivraison.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "zone")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Zone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, columnDefinition = "DOUBLE PRECISION DEFAULT 1.0")
    @Builder.Default
    private double coefficientTarif = 1.0;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "zone_code_postal", joinColumns = @JoinColumn(name = "zone_id"))
    @Column(name = "code_postal", length = 20)
    @Builder.Default
    private List<String> codesPostaux = new ArrayList<>();

    @OneToMany(mappedBy = "zone", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<Livreur> livreurs = new ArrayList<>();

    @OneToMany(mappedBy = "zone", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<Commande> secondesCommandes = new ArrayList<>();

    @OneToMany(mappedBy = "zone", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<Commande> commandes = new ArrayList<>();

    @OneToMany(mappedBy = "zone", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<GrilleTarifaire> grillesTarifaires = new ArrayList<>();
}
