package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.request.ClientRegisterRequest;
import com.TPE.GestionCommandeLivraison.dto.response.UserResponse;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthRestController {

    private final UserService userService;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody ClientRegisterRequest request) {
        return userService.registerClient(request);
    }

    @GetMapping("/me")
    public UserResponse me() {
        return userService.findById(currentUserProvider.getCurrentUser().getId());
    }
}
