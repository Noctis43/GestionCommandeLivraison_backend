package com.TPE.GestionCommandeLivraison.entity;

import com.TPE.GestionCommandeLivraison.enumeration.ActionResolutionIncident;
import com.TPE.GestionCommandeLivraison.enumeration.StatutIncident;
import com.TPE.GestionCommandeLivraison.enumeration.TypeIncident;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "incident")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"commande", "livreur"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TypeIncident type;

    @Column(nullable = false)
    private LocalDateTime date;

    @Column(nullable = false, length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutIncident statut;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private ActionResolutionIncident actionResolution;

    @Column(length = 1000)
    private String resolution;

    private LocalDateTime dateResolution;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_id", nullable = false)
    private Commande commande;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livreur_id", nullable = false)
    private Livreur livreur;
}
