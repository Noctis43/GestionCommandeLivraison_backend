package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.request.VehicleRequest;
import com.TPE.GestionCommandeLivraison.dto.response.VehicleResponse;
import com.TPE.GestionCommandeLivraison.entity.Vehicule;
import com.TPE.GestionCommandeLivraison.exception.ConflictException;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.mapper.VehicleMapper;
import com.TPE.GestionCommandeLivraison.repository.VehiculeRepository;
import com.TPE.GestionCommandeLivraison.service.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleServiceImpl implements VehicleService {

    private final VehiculeRepository vehiculeRepository;
    private final VehicleMapper vehicleMapper;

    @Override
    public VehicleResponse create(VehicleRequest request) {
        vehiculeRepository.findByImmatriculation(request.getImmatriculation()).ifPresent(v -> {
            throw new ConflictException("Un véhicule existe déjà avec cette immatriculation : " + request.getImmatriculation());
        });

        Vehicule vehicule = Vehicule.builder()
                .type(request.getType())
                .immatriculation(request.getImmatriculation())
                .marque(request.getMarque())
                .modele(request.getModele())
                .capaciteChargeKg(request.getCapaciteChargeKg())
                .capaciteVolumeM3(request.getCapaciteVolumeM3())
                .enService(request.isEnService())
                .build();

        Vehicule saved = vehiculeRepository.save(vehicule);
        return vehicleMapper.toResponse(saved);
    }

    @Override
    public VehicleResponse update(Long id, VehicleRequest request) {
        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule non trouvé avec l'id : " + id));

        vehicule.setType(request.getType());
        vehicule.setImmatriculation(request.getImmatriculation());
        vehicule.setMarque(request.getMarque());
        vehicule.setModele(request.getModele());
        vehicule.setCapaciteChargeKg(request.getCapaciteChargeKg());
        vehicule.setCapaciteVolumeM3(request.getCapaciteVolumeM3());
        vehicule.setEnService(request.isEnService());

        Vehicule saved = vehiculeRepository.save(vehicule);
        return vehicleMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse findById(Long id) {
        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule non trouvé avec l'id : " + id));
        return vehicleMapper.toResponse(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehicleResponse> findAll(Pageable pageable) {
        return vehiculeRepository.findAll(pageable).map(vehicleMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> findAllList() {
        return vehiculeRepository.findAll().stream().map(vehicleMapper::toResponse).toList();
    }

    @Override
    public void delete(Long id) {
        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule non trouvé avec l'id : " + id));
        vehiculeRepository.delete(vehicule);
    }

    @Override
    public VehicleResponse putInService(Long id) {
        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule non trouvé avec l'id : " + id));
        vehicule.setEnService(true);
        Vehicule saved = vehiculeRepository.save(vehicule);
        return vehicleMapper.toResponse(saved);
    }

    @Override
    public VehicleResponse takeOutOfService(Long id) {
        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule non trouvé avec l'id : " + id));
        vehicule.setEnService(false);
        Vehicule saved = vehiculeRepository.save(vehicule);
        return vehicleMapper.toResponse(saved);
    }
}
