package com.TPE.GestionCommandeLivraison.mapper;

import com.TPE.GestionCommandeLivraison.dto.request.AddressRequest;
import com.TPE.GestionCommandeLivraison.dto.response.AddressResponse;
import com.TPE.GestionCommandeLivraison.entity.Adresse;
import org.springframework.stereotype.Component;

@Component
public class AddressMapper {

    public AddressResponse toResponse(Adresse adresse) {
        if (adresse == null) {
            return null;
        }

        return AddressResponse.builder()
                .id(adresse.getId())
                .rue(adresse.getRue())
                .complement(adresse.getComplement())
                .ville(adresse.getVille())
                .codePostal(adresse.getCodePostal())
                .pays(adresse.getPays())
                .latitude(adresse.getLatitude())
                .longitude(adresse.getLongitude())
                .build();
    }

    public Adresse toEntity(AddressRequest request) {
        if (request == null) {
            return null;
        }

        return Adresse.builder()
                .rue(request.getRue())
                .complement(request.getComplement())
                .ville(request.getVille())
                .codePostal(request.getCodePostal())
                .pays(request.getPays())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .build();
    }
}
