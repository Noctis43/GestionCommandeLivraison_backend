package com.TPE.GestionCommandeLivraison.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "grille_tarifaire")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"administrateur", "zone"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class GrilleTarifaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false)
    private double prixBase;

    @Column(nullable = false)
    private double prixParKm;

    @Column(nullable = false)
    private double prixParKg;

    @Column(nullable = false)
    private double prixParM3;

    @Column(nullable = false, columnDefinition = "DOUBLE PRECISION DEFAULT 0.0")
    @Builder.Default
    private double majorationPrioriteBasse = 0.0;

    @Column(nullable = false, columnDefinition = "DOUBLE PRECISION DEFAULT 0.0")
    @Builder.Default
    private double majorationPrioriteNormale = 0.0;

    @Column(nullable = false)
    private double majorationPrioriteHaute;

    @Column(nullable = false)
    private double majorationPrioriteUrgente;

    @Column(nullable = false)
    private LocalDateTime dateEffective;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "administrateur_id", nullable = false)
    private Administrateur administrateur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zone_id")
    private Zone zone;
}
