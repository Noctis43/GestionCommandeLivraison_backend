package com.TPE.GestionCommandeLivraison.dto.response;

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
public class CreateOrderResponse {

    @Builder.Default
    private List<ProductionOrderResponse> commandesTextilesCreees = new ArrayList<>();

    @Builder.Default
    private List<DeliveryOrderResponse> commandesLivraisonCreees = new ArrayList<>();
}
