package com.TPE.GestionCommandeLivraison.entity;

import com.TPE.GestionCommandeLivraison.enumeration.StatutLivreur;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "livreur")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class Livreur extends Utilisateur {

    @Column(unique = true, length = 50)
    private String numeroPermis;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutLivreur statut;

    @Column(nullable = false)
    private double capaciteMaximale;

    @Column(nullable = false)
    private double capaciteRestante;

    @Column(nullable = false)
    private double noteMoyenne;

    @Column(nullable = false)
    private int nombreLivraisonsEffectuees;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicule_id")
    private Vehicule vehicule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zone_id")
    private Zone zone;

    @OneToMany(mappedBy = "livreur", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<Affectation> affectations = new ArrayList<>();

    @OneToMany(mappedBy = "livreur", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<Incident> incidentsDeclares = new ArrayList<>();
}
