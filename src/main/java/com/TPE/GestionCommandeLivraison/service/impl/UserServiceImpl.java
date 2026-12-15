package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.request.ClientRegisterRequest;
import com.TPE.GestionCommandeLivraison.dto.request.CreateUserRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateUserRequest;
import com.TPE.GestionCommandeLivraison.dto.response.UserResponse;
import com.TPE.GestionCommandeLivraison.entity.*;
import com.TPE.GestionCommandeLivraison.enumeration.RoleUtilisateur;
import com.TPE.GestionCommandeLivraison.enumeration.StatutLivreur;
import com.TPE.GestionCommandeLivraison.enumeration.TypeClient;
import com.TPE.GestionCommandeLivraison.exception.BusinessException;
import com.TPE.GestionCommandeLivraison.exception.ConflictException;
import com.TPE.GestionCommandeLivraison.exception.InvalidOperationException;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.mapper.UserMapper;
import com.TPE.GestionCommandeLivraison.repository.*;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UtilisateurRepository utilisateurRepository;
    private final AdministrateurRepository administrateurRepository;
    private final ClientRepository clientRepository;
    private final LivreurRepository livreurRepository;
    private final UtilisateurTextileRepository utilisateurTextileRepository;
    private final ZoneRepository zoneRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final CurrentUserProvider currentUserProvider;

    @Override
    public UserResponse createUser(CreateUserRequest request) {
        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Un utilisateur existe déjà avec cet email : " + request.getEmail());
        }

        String encodedPassword = passwordEncoder.encode(request.getMotDePasse());
        String typeUpper = request.getTypeUtilisateur() != null ? request.getTypeUtilisateur().toUpperCase() : "";

        Utilisateur savedUser;

        switch (typeUpper) {
            case "CLIENT" -> {
                Client client = Client.builder()
                        .nom(request.getNom())
                        .prenom(request.getPrenom())
                        .email(request.getEmail())
                        .motDePasse(encodedPassword)
                        .telephone(request.getTelephone())
                        .actif(true)
                        .type(request.getTypeClient() != null ? request.getTypeClient() : TypeClient.PARTICULIER)
                        .raisonSociale(request.getRaisonSociale())
                        .adresseFacturation(request.getAdresseFacturation())
                        .build();
                savedUser = clientRepository.save(client);
            }
            case "ADMINISTRATEUR", "ADMIN" -> {
                Administrateur admin = Administrateur.builder()
                        .nom(request.getNom())
                        .prenom(request.getPrenom())
                        .email(request.getEmail())
                        .motDePasse(encodedPassword)
                        .telephone(request.getTelephone())
                        .actif(true)
                        .niveauAcces(request.getNiveauAcces() != null ? request.getNiveauAcces() : "STANDARD")
                        .build();
                savedUser = administrateurRepository.save(admin);
            }
            case "LIVREUR" -> {
                double capMax = request.getCapaciteMaximale() != null ? request.getCapaciteMaximale() : 100.0;
                Zone zone = null;
                if (request.getZoneId() != null) {
                    zone = zoneRepository.findById(request.getZoneId())
                            .orElseThrow(() -> new ResourceNotFoundException("Zone non trouvée avec l'id : " + request.getZoneId()));
                }

                Livreur livreur = Livreur.builder()
                        .nom(request.getNom())
                        .prenom(request.getPrenom())
                        .email(request.getEmail())
                        .motDePasse(encodedPassword)
                        .telephone(request.getTelephone())
                        .actif(true)
                        .numeroPermis(request.getNumeroPermis())
                        .statut(StatutLivreur.DISPONIBLE)
                        .capaciteMaximale(capMax)
                        .capaciteRestante(capMax)
                        .noteMoyenne(5.0)
                        .nombreLivraisonsEffectuees(0)
                        .zone(zone)
                        .build();
                savedUser = livreurRepository.save(livreur);
            }
            case "UTILISATEUR_TEXTILE", "TEXTILE" -> {
                if (request.getRoleUtilisateur() == null) {
                    throw new BusinessException("Le rôle utilisateur est obligatoire pour un utilisateur textile.");
                }
                UtilisateurTextile textile = UtilisateurTextile.builder()
                        .nom(request.getNom())
                        .prenom(request.getPrenom())
                        .email(request.getEmail())
                        .motDePasse(encodedPassword)
                        .telephone(request.getTelephone())
                        .actif(true)
                        .role(request.getRoleUtilisateur())
                        .build();
                savedUser = utilisateurTextileRepository.save(textile);
            }
            default -> throw new BusinessException("Type d'utilisateur inconnu : " + request.getTypeUtilisateur());
        }

        return userMapper.toResponse(savedUser);
    }

    @Override
    public UserResponse registerClient(ClientRegisterRequest request) {
        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Un compte existe déjà avec cet email : " + request.getEmail());
        }

        String encodedPassword = passwordEncoder.encode(request.getMotDePasse());

        Client client = Client.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .email(request.getEmail())
                .motDePasse(encodedPassword)
                .telephone(request.getTelephone())
                .actif(true)
                .type(request.getType() != null ? request.getType() : TypeClient.PARTICULIER)
                .raisonSociale(request.getRaisonSociale())
                .adresseFacturation(request.getAdresseFacturation())
                .build();

        Client saved = clientRepository.save(client);
        return userMapper.toResponse(saved);
    }

    @Override
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        Utilisateur user = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'id : " + id));

        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setTelephone(request.getTelephone());

        if (request.getMotDePasse() != null && !request.getMotDePasse().isBlank()) {
            user.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));
        }

        if (request.getActif() != null) {
            user.setActif(request.getActif());
        }

        if (user instanceof Client client) {
            if (request.getTypeClient() != null) {
                client.setType(request.getTypeClient());
            }
            if (request.getRaisonSociale() != null) {
                client.setRaisonSociale(request.getRaisonSociale());
            }
            if (request.getAdresseFacturation() != null) {
                client.setAdresseFacturation(request.getAdresseFacturation());
            }
        } else if (user instanceof Administrateur admin) {
            if (request.getNiveauAcces() != null) {
                admin.setNiveauAcces(request.getNiveauAcces());
            }
        } else if (user instanceof Livreur livreur) {
            if (request.getNumeroPermis() != null) {
                livreur.setNumeroPermis(request.getNumeroPermis());
            }
            if (request.getCapaciteMaximale() != null) {
                livreur.setCapaciteMaximale(request.getCapaciteMaximale());
            }
            if (request.getZoneId() != null) {
                Zone zone = zoneRepository.findById(request.getZoneId())
                        .orElseThrow(() -> new ResourceNotFoundException("Zone non trouvée avec l'id : " + request.getZoneId()));
                livreur.setZone(zone);
            }
        } else if (user instanceof UtilisateurTextile textile) {
            if (request.getRoleUtilisateur() != null) {
                textile.setRole(request.getRoleUtilisateur());
            }
        }

        Utilisateur updated = utilisateurRepository.save(user);
        return userMapper.toResponse(updated);
    }

    @Override
    public void deactivateUser(Long id) {
        Utilisateur user = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'id : " + id));
        user.setActif(false);
        utilisateurRepository.save(user);
    }

    @Override
    public void deleteUser(Long id) {
        Utilisateur user = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'id : " + id));

        if (id.equals(currentUserProvider.getCurrentUser().getId())) {
            throw new InvalidOperationException("Vous ne pouvez pas supprimer votre propre compte.");
        }

        if (hasLinkedData(user)) {
            throw new ConflictException("Impossible de supprimer cet utilisateur car il est référencé par des données existantes. Désactivez-le à la place.");
        }

        utilisateurRepository.delete(user);
    }

    private boolean hasLinkedData(Utilisateur user) {
        if (user instanceof Client client) {
            return !client.getCommandesTextiles().isEmpty() || !client.getCommandesLivraison().isEmpty();
        }
        if (user instanceof Livreur livreur) {
            return !livreur.getAffectations().isEmpty() || !livreur.getIncidentsDeclares().isEmpty();
        }
        if (user instanceof Administrateur admin) {
            return !admin.getGrillesTarifaires().isEmpty();
        }
        if (user instanceof UtilisateurTextile textile) {
            return !textile.getEtapesResponsable().isEmpty() || !textile.getHistoriquesAuteur().isEmpty();
        }
        return false;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        Utilisateur user = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'id : " + id));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> findAll(Pageable pageable, String search, String typeUtilisateur, Boolean actif) {
        Page<Utilisateur> usersPage = utilisateurRepository.searchUsers(search, actif, pageable);

        List<UserResponse> content = usersPage.getContent().stream()
                .filter(u -> {
                    if (typeUtilisateur == null || typeUtilisateur.isBlank()) {
                        return true;
                    }
                    String t = typeUtilisateur.toUpperCase();
                    return switch (t) {
                        case "CLIENT" -> u instanceof Client;
                        case "ADMINISTRATEUR", "ADMIN" -> u instanceof Administrateur;
                        case "LIVREUR" -> u instanceof Livreur;
                        case "UTILISATEUR_TEXTILE", "TEXTILE" -> u instanceof UtilisateurTextile;
                        default -> true;
                    };
                })
                .map(userMapper::toResponse)
                .toList();

        return new PageImpl<>(content, pageable, usersPage.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> searchClients(String search, Pageable pageable) {
        return clientRepository.searchClients(search, pageable)
                .map(userMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> findByRole(RoleUtilisateur role) {
        return utilisateurTextileRepository.findByRole(role).stream()
                .map(userMapper::toResponse)
                .toList();
    }
}
