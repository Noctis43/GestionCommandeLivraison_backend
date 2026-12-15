package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.request.VehicleRequest;
import com.TPE.GestionCommandeLivraison.dto.response.VehicleResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VehicleService {

    VehicleResponse create(VehicleRequest request);

    VehicleResponse update(Long id, VehicleRequest request);

    VehicleResponse findById(Long id);

    Page<VehicleResponse> findAll(Pageable pageable);

    List<VehicleResponse> findAllList();

    void delete(Long id);

    VehicleResponse putInService(Long id);

    VehicleResponse takeOutOfService(Long id);
}
