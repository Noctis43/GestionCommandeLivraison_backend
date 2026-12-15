package com.TPE.GestionCommandeLivraison.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode
public class StatistiqueRapport {

    private LocalDateTime periodeDebut;
    private LocalDateTime periodeFin;
    private int nombreLivraisons;
    private double tauxReussite;
    private double delaiMoyenMinutes;
    private double chiffreAffaires;
}
