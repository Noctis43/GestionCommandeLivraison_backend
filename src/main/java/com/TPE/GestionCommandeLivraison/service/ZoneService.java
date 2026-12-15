package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.request.ZoneRequest;
import com.TPE.GestionCommandeLivraison.dto.response.ZoneResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ZoneService {

    ZoneResponse create(ZoneRequest request);

    ZoneResponse update(Long id, ZoneRequest request);

    ZoneResponse findById(Long id);

    Page<ZoneResponse> findAll(Pageable pageable);

    List<ZoneResponse> findAllList();

    void delete(Long id);
}
