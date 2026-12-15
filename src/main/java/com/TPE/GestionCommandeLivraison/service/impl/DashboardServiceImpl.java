package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.response.*;
import com.TPE.GestionCommandeLivraison.enumeration.TypeProduit;
import com.TPE.GestionCommandeLivraison.repository.ClientRepository;
import com.TPE.GestionCommandeLivraison.repository.GrilleTarifaireRepository;
import com.TPE.GestionCommandeLivraison.repository.LivreurRepository;
import com.TPE.GestionCommandeLivraison.repository.ProductRepository;
import com.TPE.GestionCommandeLivraison.repository.UtilisateurRepository;
import com.TPE.GestionCommandeLivraison.service.DashboardService;
import com.TPE.GestionCommandeLivraison.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final UtilisateurRepository utilisateurRepository;
    private final ClientRepository clientRepository;
    private final LivreurRepository livreurRepository;
    private final ProductRepository productRepository;
    private final GrilleTarifaireRepository grilleTarifaireRepository;
    private final StatisticsService statisticsService;

    @Override
    public AdminDashboardResponse getDashboard() {
        LocalDate now = LocalDate.now();
        LocalDate firstDayOfMonth = now.withDayOfMonth(1);

        long nbUsers = utilisateurRepository.findByActif(true, Pageable.unpaged()).getTotalElements();
        long nbClients = clientRepository.count();
        long nbLivreurs = livreurRepository.count();

        ProductionStatisticsResponse prodStats = statisticsService.getProductionStatistics(firstDayOfMonth, now);
        DeliveryStatisticsResponse delivStats = statisticsService.getDeliveryStatistics(firstDayOfMonth, now, null, null);
        RevenueStatisticsResponse revStats = statisticsService.getRevenueStatistics(firstDayOfMonth, now);

        long grillesActivesCount = grilleTarifaireRepository.findAll().stream()
                .filter(g -> g.isActive())
                .count();

        long prodInStock = productRepository.findByType(TypeProduit.EN_STOCK, Pageable.unpaged()).getTotalElements();

        return AdminDashboardResponse.builder()
                .nombreUtilisateursActifs(nbUsers)
                .nombreClients(nbClients)
                .nombreLivreurs(nbLivreurs)
                .nombreCommandesDuMois(prodStats.getTotalCommandes() + delivStats.getTotalLivraisons())
                .chiffreAffairesDuMois(revStats.getChiffreAffairesTotal())
                .tauxSatisfactionGlobal(delivStats.getTauxReussite())
                .productionStats(prodStats)
                .deliveryStats(delivStats)
                .grillesActivesCount(grillesActivesCount)
                .produitsEnStockCount(prodInStock)
                .build();
    }
}
