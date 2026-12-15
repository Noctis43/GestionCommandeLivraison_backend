package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.request.ClientRegisterRequest;
import com.TPE.GestionCommandeLivraison.dto.request.CreateUserRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateUserRequest;
import com.TPE.GestionCommandeLivraison.dto.response.UserResponse;
import com.TPE.GestionCommandeLivraison.enumeration.RoleUtilisateur;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {

    UserResponse createUser(CreateUserRequest request);

    UserResponse registerClient(ClientRegisterRequest request);

    UserResponse updateUser(Long id, UpdateUserRequest request);

    void deactivateUser(Long id);

    void deleteUser(Long id);

    UserResponse findById(Long id);

    Page<UserResponse> findAll(Pageable pageable, String search, String typeUtilisateur, Boolean actif);

    Page<UserResponse> searchClients(String search, Pageable pageable);

    List<UserResponse> findByRole(RoleUtilisateur role);
}
