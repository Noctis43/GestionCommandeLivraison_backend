package com.TPE.GestionCommandeLivraison.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "adresse")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Adresse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, length = 200)
    private String rue;

    @Column(length = 200)
    private String complement;

    @Column(nullable = false, length = 100)
    private String ville;

    @Column(nullable = false, length = 20)
    private String codePostal;

    @Column(nullable = false, length = 100)
    private String pays;

    @Column(nullable = false, columnDefinition = "DOUBLE PRECISION DEFAULT 0.0")
    @Builder.Default
    private double latitude = 0.0;

    @Column(nullable = false, columnDefinition = "DOUBLE PRECISION DEFAULT 0.0")
    @Builder.Default
    private double longitude = 0.0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = true)
    private Client client;

    @OneToMany(mappedBy = "adresseEnlevement", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<Commande> commandesEnlevement = new ArrayList<>();

    @OneToMany(mappedBy = "adresseLivraison", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<Commande> commandesLivraison = new ArrayList<>();
}
