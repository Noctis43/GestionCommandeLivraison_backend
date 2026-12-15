package com.TPE.GestionCommandeLivraison.mapper;

import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.PackageResponse;
import com.TPE.GestionCommandeLivraison.entity.Commande;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DeliveryOrderMapper {

    private final PackageMapper packageMapper;

    public DeliveryOrderResponse toResponse(Commande entity) {
        if (entity == null) {
            return null;
        }

        List<PackageResponse> colisList = (entity.getColis() != null)
                ? entity.getColis().stream().map(packageMapper::toResponse).toList()
                : List.of();

        String adresseComplete = null;
        if (entity.getAdresseLivraison() != null) {
            var a = entity.getAdresseLivraison();
            adresseComplete = a.getRue() + (a.getComplement() != null ? " " + a.getComplement() : "") + ", " + a.getCodePostal() + " " + a.getVille() + ", " + a.getPays();
        }

        return DeliveryOrderResponse.builder()
                .id(entity.getId())
                .numero(entity.getNumero())
                .statut(entity.getStatut())
                .priorite(entity.getPriorite())
                .dateCreation(entity.getDateCreation())
                .datePrevue(entity.getDatePrevue())
                .prix(entity.getPrix())
                .poidsTotal(entity.getPoidsTotal())
                .volumeTotal(entity.getVolumeTotal())
                .distanceKm(entity.getDistanceKm())
                .codeConfirmation(entity.getCodeConfirmationLivraison())
                .referenceSignature(entity.getReferenceSignature())
                .clientId(entity.getClient() != null ? entity.getClient().getId() : null)
                .adresseLivraisonId(entity.getAdresseLivraison() != null ? entity.getAdresseLivraison().getId() : null)
                .adresseLivraisonComplete(adresseComplete)
                .zoneId(entity.getZone() != null ? entity.getZone().getId() : null)
                .zoneNom(entity.getZone() != null ? entity.getZone().getNom() : null)
                .colis(colisList)
                .build();
    }
}
