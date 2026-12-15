package com.TPE.GestionCommandeLivraison.entity;

import com.TPE.GestionCommandeLivraison.enumeration.RoleUtilisateur;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "utilisateur_textile")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class UtilisateurTextile extends Utilisateur {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private RoleUtilisateur role;

    @OneToMany(mappedBy = "responsable", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<EtapeWorkflow> etapesResponsable = new ArrayList<>();

    @OneToMany(mappedBy = "auteur", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<HistoriqueEtape> historiquesAuteur = new ArrayList<>();
}
