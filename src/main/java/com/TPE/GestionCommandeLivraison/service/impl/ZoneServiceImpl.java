package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.request.ZoneRequest;
import com.TPE.GestionCommandeLivraison.dto.response.ZoneResponse;
import com.TPE.GestionCommandeLivraison.entity.Zone;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.mapper.ZoneMapper;
import com.TPE.GestionCommandeLivraison.repository.ZoneRepository;
import com.TPE.GestionCommandeLivraison.service.ZoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ZoneServiceImpl implements ZoneService {

    private final ZoneRepository zoneRepository;
    private final ZoneMapper zoneMapper;

    @Override
    public ZoneResponse create(ZoneRequest request) {
        Zone zone = Zone.builder()
                .nom(request.getNom())
                .description(request.getDescription())
                .coefficientTarif(request.getCoefficientTarif() != null && request.getCoefficientTarif() > 0 ? request.getCoefficientTarif() : 1.0)
                .codesPostaux(request.getCodesPostaux() != null ? new ArrayList<>(request.getCodesPostaux()) : new ArrayList<>())
                .build();

        Zone saved = zoneRepository.save(zone);
        return zoneMapper.toResponse(saved);
    }

    @Override
    public ZoneResponse update(Long id, ZoneRequest request) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zone non trouvée avec l'id : " + id));

        zone.setNom(request.getNom());
        zone.setDescription(request.getDescription());
        if (request.getCoefficientTarif() != null && request.getCoefficientTarif() > 0) {
            zone.setCoefficientTarif(request.getCoefficientTarif());
        }
        if (request.getCodesPostaux() != null) {
            zone.setCodesPostaux(new ArrayList<>(request.getCodesPostaux()));
        }

        Zone saved = zoneRepository.save(zone);
        return zoneMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ZoneResponse findById(Long id) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zone non trouvée avec l'id : " + id));
        return zoneMapper.toResponse(zone);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ZoneResponse> findAll(Pageable pageable) {
        return zoneRepository.findAll(pageable).map(zoneMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ZoneResponse> findAllList() {
        return zoneRepository.findAll().stream().map(zoneMapper::toResponse).toList();
    }

    @Override
    public void delete(Long id) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zone non trouvée avec l'id : " + id));
        zoneRepository.delete(zone);
    }
}
