package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.request.AddressRequest;
import com.TPE.GestionCommandeLivraison.dto.response.AddressResponse;

import java.util.List;

public interface AdresseService {

    AddressResponse create(Long clientId, AddressRequest request);

    List<AddressResponse> findByClient(Long clientId);

    AddressResponse update(Long clientId, Long addressId, AddressRequest request);

    void delete(Long clientId, Long addressId);
}
