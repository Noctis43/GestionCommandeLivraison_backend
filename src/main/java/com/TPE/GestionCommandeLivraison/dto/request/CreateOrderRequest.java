package com.TPE.GestionCommandeLivraison.dto.request;

import com.TPE.GestionCommandeLivraison.enumeration.PrioriteCommande;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderRequest {

    @NotEmpty(message = "La commande doit contenir au moins un produit")
    @Valid
    @Builder.Default
    private List<OrderLineItemRequest> lignes = new ArrayList<>();

    @NotNull(message = "L'adresse de livraison est obligatoire")
    private Long adresseLivraisonId;

    @Builder.Default
    private PrioriteCommande priorite = PrioriteCommande.NORMALE;
}
