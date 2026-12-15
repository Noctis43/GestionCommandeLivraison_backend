package com.TPE.GestionCommandeLivraison.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "preuve_livraison")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"commande"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PreuveLivraison {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    private LocalDateTime dateHeure;

    @Column(length = 100)
    private String nomReceptionnaire;

    @Column(length = 50)
    private String codeConfirmation;

    @Column(length = 255)
    private String signatureUrl;

    @Column(length = 1000)
    private String commentaire;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_id", nullable = false, unique = true)
    private Commande commande;

    public boolean estComplete() {
        return nomReceptionnaire != null && !nomReceptionnaire.isBlank()
                && codeConfirmation != null && !codeConfirmation.isBlank()
                && dateHeure != null;
    }
}
