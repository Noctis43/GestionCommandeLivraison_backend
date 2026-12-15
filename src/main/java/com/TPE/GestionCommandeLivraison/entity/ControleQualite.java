package com.TPE.GestionCommandeLivraison.entity;

import com.TPE.GestionCommandeLivraison.enumeration.ResultatControle;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Entity
@Table(name = "controle_qualite")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString(exclude = {"commandeTextile"})
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class ControleQualite extends EtapeWorkflow {

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private ResultatControle resultat;

    private LocalDate dateControle;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_textile_id", nullable = false, unique = true)
    private CommandeTextile commandeTextile;
}
