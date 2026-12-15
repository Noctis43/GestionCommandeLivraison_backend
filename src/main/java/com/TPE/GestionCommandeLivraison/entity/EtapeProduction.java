package com.TPE.GestionCommandeLivraison.entity;

import com.TPE.GestionCommandeLivraison.enumeration.TypeEtape;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "etape_production")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class EtapeProduction extends EtapeWorkflow {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TypeEtape type;

    @Column(nullable = false)
    private int ordre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_textile_id", nullable = false)
    private CommandeTextile commandeTextile;

    @OneToMany(mappedBy = "etapeProduction", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<QuantiteEtape> quantitesTraitees = new ArrayList<>();
}
