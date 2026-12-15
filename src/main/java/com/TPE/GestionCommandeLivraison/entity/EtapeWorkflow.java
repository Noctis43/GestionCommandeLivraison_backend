package com.TPE.GestionCommandeLivraison.entity;

import com.TPE.GestionCommandeLivraison.enumeration.StatutEtape;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "etape_workflow")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public abstract class EtapeWorkflow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutEtape statut;

    private LocalDate dateDebut;

    private LocalDate dateFinPrevue;

    private LocalDate dateFinReelle;

    @Column(length = 1000)
    private String commentaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id")
    private UtilisateurTextile responsable;

    @OneToMany(mappedBy = "etapeWorkflow", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<HistoriqueEtape> historiques = new ArrayList<>();

    // Chaque sous-classe (EtapeProduction, ControleQualite, LivraisonTextile) possède
    // déjà un champ "commandeTextile" ; son getter Lombok implémente cette méthode.
    public abstract CommandeTextile getCommandeTextile();
}
