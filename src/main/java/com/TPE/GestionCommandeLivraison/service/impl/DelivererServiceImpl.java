package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.request.CreateUserRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateDelivererRequest;
import com.TPE.GestionCommandeLivraison.dto.response.DelivererResponse;
import com.TPE.GestionCommandeLivraison.dto.response.UserResponse;
import com.TPE.GestionCommandeLivraison.entity.Livreur;
import com.TPE.GestionCommandeLivraison.entity.Vehicule;
import com.TPE.GestionCommandeLivraison.entity.Zone;
import com.TPE.GestionCommandeLivraison.enumeration.StatutLivreur;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.mapper.DelivererMapper;
import com.TPE.GestionCommandeLivraison.repository.LivreurRepository;
import com.TPE.GestionCommandeLivraison.repository.VehiculeRepository;
import com.TPE.GestionCommandeLivraison.repository.ZoneRepository;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.DelivererService;
import com.TPE.GestionCommandeLivraison.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DelivererServiceImpl implements DelivererService {

    private final LivreurRepository livreurRepository;
    private final VehiculeRepository vehiculeRepository;
    private final ZoneRepository zoneRepository;
    private final UserService userService;
    private final DelivererMapper delivererMapper;
    private final CurrentUserProvider currentUserProvider;

    @Override
    public DelivererResponse create(CreateUserRequest request) {
        request.setTypeUtilisateur("LIVREUR");
        UserResponse userResponse = userService.createUser(request);

        Livreur livreur = livreurRepository.findById(userResponse.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Livreur non trouvé après création : " + userResponse.getId()));

        if (request.getVehiculeId() != null) {
            Vehicule v = vehiculeRepository.findById(request.getVehiculeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Véhicule non trouvé avec l'id : " + request.getVehiculeId()));
            livreur.setVehicule(v);
        }

        if (request.getZoneId() != null) {
            Zone z = zoneRepository.findById(request.getZoneId())
                    .orElseThrow(() -> new ResourceNotFoundException("Zone non trouvée avec l'id : " + request.getZoneId()));
            livreur.setZone(z);
        }

        if (request.getNumeroPermis() != null) {
            livreur.setNumeroPermis(request.getNumeroPermis());
        }

        Livreur saved = livreurRepository.save(livreur);
        return delivererMapper.toResponse(saved);
    }

    @Override
    public DelivererResponse update(Long id, UpdateDelivererRequest request) {
        Livreur livreur = livreurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livreur non trouvé avec l'id : " + id));

        if (request.getNumeroPermis() != null) {
            livreur.setNumeroPermis(request.getNumeroPermis());
        }

        if (request.getVehiculeId() != null) {
            Vehicule v = vehiculeRepository.findById(request.getVehiculeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Véhicule non trouvé avec l'id : " + request.getVehiculeId()));
            livreur.setVehicule(v);
        }

        if (request.getZoneId() != null) {
            Zone z = zoneRepository.findById(request.getZoneId())
                    .orElseThrow(() -> new ResourceNotFoundException("Zone non trouvée avec l'id : " + request.getZoneId()));
            livreur.setZone(z);
        }

        if (request.getCapaciteMaximale() != null) {
            double oldMax = livreur.getCapaciteMaximale();
            double newMax = request.getCapaciteMaximale();
            double diff = newMax - oldMax;
            livreur.setCapaciteMaximale(newMax);
            livreur.setCapaciteRestante(Math.max(0.0, livreur.getCapaciteRestante() + diff));
        }

        Livreur saved = livreurRepository.save(livreur);
        return delivererMapper.toResponse(saved);
    }

    @Override
    public void delete(Long id) {
        if (!livreurRepository.existsById(id)) {
            throw new ResourceNotFoundException("Livreur non trouvé avec l'id : " + id);
        }
        userService.deleteUser(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DelivererResponse> findAll(Pageable pageable, StatutLivreur statut) {
        if (statut != null) {
            List<DelivererResponse> list = livreurRepository.findByStatut(statut).stream()
                    .map(delivererMapper::toResponse)
                    .toList();
            return new PageImpl<>(list, pageable, list.size());
        }
        return livreurRepository.findAll(pageable).map(delivererMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DelivererResponse> findAvailable() {
        return livreurRepository.findByStatut(StatutLivreur.DISPONIBLE).stream()
                .filter(Livreur::isActif)
                .map(delivererMapper::toResponse)
                .toList();
    }

    @Override
    public DelivererResponse updateStatus(Long id, StatutLivreur statut) {
        currentUserProvider.checkDelivererOwnership(id);

        Livreur livreur = livreurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livreur non trouvé avec l'id : " + id));

        livreur.setStatut(statut);
        Livreur saved = livreurRepository.save(livreur);
        return delivererMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public DelivererResponse findById(Long id) {
        Livreur livreur = livreurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livreur non trouvé avec l'id : " + id));
        return delivererMapper.toResponse(livreur);
    }

    @Override
    @Transactional(readOnly = true)
    public DelivererResponse getMyStats(Long delivererId) {
        currentUserProvider.checkDelivererOwnership(delivererId);
        Livreur livreur = livreurRepository.findById(delivererId)
                .orElseThrow(() -> new ResourceNotFoundException("Livreur non trouvé avec l'id : " + delivererId));
        return delivererMapper.toResponse(livreur);
    }
}
