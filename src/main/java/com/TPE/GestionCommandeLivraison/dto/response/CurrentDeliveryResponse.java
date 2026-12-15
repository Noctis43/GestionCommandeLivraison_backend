package com.TPE.GestionCommandeLivraison.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CurrentDeliveryResponse {
    private DeliveryOrderResponse order;
    private List<PackageResponse> packages;
    private ProofOfDeliveryResponse proof;
}
