package com.TPE.GestionCommandeLivraison.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RevenueStatisticsResponse {

    private LocalDate periodeDebut;
    private LocalDate periodeFin;
    private BigDecimal chiffreAffairesTotal;
    private BigDecimal chiffreAffairesTextile;
    private BigDecimal chiffreAffairesLivraison;
    private BigDecimal panierMoyen;
}
