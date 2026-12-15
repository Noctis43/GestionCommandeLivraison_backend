package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.request.AddressRequest;
import com.TPE.GestionCommandeLivraison.dto.response.AddressResponse;
import com.TPE.GestionCommandeLivraison.entity.Adresse;
import com.TPE.GestionCommandeLivraison.entity.Client;
import com.TPE.GestionCommandeLivraison.exception.ConflictException;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.mapper.AddressMapper;
import com.TPE.GestionCommandeLivraison.repository.AdresseRepository;
import com.TPE.GestionCommandeLivraison.repository.ClientRepository;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.AdresseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AdresseServiceImpl implements AdresseService {

    private final AdresseRepository adresseRepository;
    private final ClientRepository clientRepository;
    private final AddressMapper addressMapper;
    private final CurrentUserProvider currentUserProvider;

    @Override
    public AddressResponse create(Long clientId, AddressRequest request) {
        currentUserProvider.checkClientOwnership(clientId);

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client non trouvé avec l'id : " + clientId));

        Adresse adresse = addressMapper.toEntity(request);
        adresse.setClient(client);

        Adresse saved = adresseRepository.save(adresse);
        return addressMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> findByClient(Long clientId) {
        currentUserProvider.checkClientOwnership(clientId);

        return adresseRepository.findByClientId(clientId).stream()
                .map(addressMapper::toResponse)
                .toList();
    }

    @Override
    public AddressResponse update(Long clientId, Long addressId, AddressRequest request) {
        currentUserProvider.checkClientOwnership(clientId);

        Adresse adresse = findOwnedAddress(clientId, addressId);
        adresse.setRue(request.getRue());
        adresse.setComplement(request.getComplement());
        adresse.setVille(request.getVille());
        adresse.setCodePostal(request.getCodePostal());
        adresse.setPays(request.getPays());
        adresse.setLatitude(request.getLatitude());
        adresse.setLongitude(request.getLongitude());

        Adresse saved = adresseRepository.save(adresse);
        return addressMapper.toResponse(saved);
    }

    @Override
    public void delete(Long clientId, Long addressId) {
        currentUserProvider.checkClientOwnership(clientId);

        Adresse adresse = findOwnedAddress(clientId, addressId);
        if (!adresse.getCommandesLivraison().isEmpty() || !adresse.getCommandesEnlevement().isEmpty()) {
            throw new ConflictException("Impossible de supprimer l'adresse car elle est utilisée par des commandes de livraison.");
        }

        adresse.getClient().getAdresses().remove(adresse);
        adresseRepository.delete(adresse);
    }

    private Adresse findOwnedAddress(Long clientId, Long addressId) {
        Adresse adresse = adresseRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Adresse non trouvée avec l'id : " + addressId));

        if (adresse.getClient() == null || !adresse.getClient().getId().equals(clientId)) {
            throw new ResourceNotFoundException("Adresse " + addressId + " non trouvée pour le client : " + clientId);
        }
        return adresse;
    }
}
