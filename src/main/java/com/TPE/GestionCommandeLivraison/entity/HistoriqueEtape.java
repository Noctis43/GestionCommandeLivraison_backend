package com.TPE.GestionCommandeLivraison.entity;

import com.TPE.GestionCommandeLivraison.enumeration.StatutEtape;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "historique_etape")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"etapeWorkflow", "auteur"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class HistoriqueEtape {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private StatutEtape ancienStatut;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutEtape nouveauStatut;

    @Column(nullable = false)
    private LocalDateTime dateChangement;

    @Column(length = 1000)
    private String commentaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etape_workflow_id", nullable = false)
    private EtapeWorkflow etapeWorkflow;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auteur_id")
    private UtilisateurTextile auteur;
}
