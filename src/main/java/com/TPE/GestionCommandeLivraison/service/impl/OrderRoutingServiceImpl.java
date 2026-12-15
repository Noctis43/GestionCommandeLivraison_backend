package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.request.CreateOrderRequest;
import com.TPE.GestionCommandeLivraison.dto.request.OrderLineItemRequest;
import com.TPE.GestionCommandeLivraison.dto.response.CreateOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionOrderResponse;
import com.TPE.GestionCommandeLivraison.entity.Produit;
import com.TPE.GestionCommandeLivraison.enumeration.TypeProduit;
import com.TPE.GestionCommandeLivraison.exception.BusinessException;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.repository.ProductRepository;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.DeliveryOrderService;
import com.TPE.GestionCommandeLivraison.service.OrderRoutingService;
import com.TPE.GestionCommandeLivraison.service.ProductionOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderRoutingServiceImpl implements OrderRoutingService {

    private final ProductRepository productRepository;
    private final ProductionOrderService productionOrderService;
    private final DeliveryOrderService deliveryOrderService;
    private final CurrentUserProvider currentUserProvider;

    @Override
    public CreateOrderResponse createOrder(Long clientId, CreateOrderRequest request) {
        currentUserProvider.checkClientOwnership(clientId);

        List<OrderLineItemRequest> lignesSurMesure = new ArrayList<>();
        List<OrderLineItemRequest> lignesEnStock = new ArrayList<>();

        for (OrderLineItemRequest item : request.getLignes()) {
            Produit p = productRepository.findById(item.getProduitId())
                    .orElseThrow(() -> new ResourceNotFoundException("Produit non trouvé avec l'id : " + item.getProduitId()));

            if (p.getType() == TypeProduit.SUR_MESURE) {
                lignesSurMesure.add(item);
            } else if (p.getType() == TypeProduit.EN_STOCK) {
                if (!p.estDisponibleImmediatement() || p.getQuantiteStock() < item.getQuantite()) {
                    throw new BusinessException("Le produit " + p.getNom() + " n'est pas disponible immédiatement en quantité suffisante.");
                }
                lignesEnStock.add(item);
            } else {
                throw new BusinessException("Type de produit inconnu : " + p.getType());
            }
        }

        CreateOrderResponse response = new CreateOrderResponse();

        if (!lignesSurMesure.isEmpty()) {
            ProductionOrderResponse prodOrder = productionOrderService.createOrder(clientId, lignesSurMesure);
            response.getCommandesTextilesCreees().add(prodOrder);
        }

        if (!lignesEnStock.isEmpty()) {
            DeliveryOrderResponse delivOrder = deliveryOrderService.createDirectOrderWithPriority(
                    clientId,
                    lignesEnStock,
                    request.getAdresseLivraisonId(),
                    request.getPriorite()
            );
            response.getCommandesLivraisonCreees().add(delivOrder);
        }

        return response;
    }
}
