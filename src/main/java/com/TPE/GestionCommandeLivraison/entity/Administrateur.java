package com.TPE.GestionCommandeLivraison.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "administrateur")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class Administrateur extends Utilisateur {

    @Column(length = 100)
    private String niveauAcces;

    @OneToMany(mappedBy = "administrateur", fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<GrilleTarifaire> grillesTarifaires = new ArrayList<>();
}
