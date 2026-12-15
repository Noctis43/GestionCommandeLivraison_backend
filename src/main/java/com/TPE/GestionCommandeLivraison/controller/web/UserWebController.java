package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.request.CreateUserRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateUserRequest;
import com.TPE.GestionCommandeLivraison.dto.response.UserResponse;
import com.TPE.GestionCommandeLivraison.enumeration.RoleUtilisateur;
import com.TPE.GestionCommandeLivraison.enumeration.TypeClient;
import com.TPE.GestionCommandeLivraison.repository.ZoneRepository;
import com.TPE.GestionCommandeLivraison.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class UserWebController {

    private final UserService userService;
    private final ZoneRepository zoneRepository;

    @GetMapping
    public String listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Boolean actif,
            Model model) {

        Page<UserResponse> usersPage = userService.findAll(PageRequest.of(page, size), search, type, actif);
        model.addAttribute("usersPage", usersPage);
        model.addAttribute("search", search);
        model.addAttribute("type", type);
        model.addAttribute("actif", actif);
        return "admin/users-list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("userRequest", new CreateUserRequest());
        model.addAttribute("roles", RoleUtilisateur.values());
        model.addAttribute("typesClient", TypeClient.values());
        model.addAttribute("zones", zoneRepository.findAll());
        return "admin/user-form";
    }

    @PostMapping
    public String createUser(
            @Valid @ModelAttribute("userRequest") CreateUserRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", RoleUtilisateur.values());
            model.addAttribute("typesClient", TypeClient.values());
            model.addAttribute("zones", zoneRepository.findAll());
            return "admin/user-form";
        }

        try {
            userService.createUser(request);
            redirectAttributes.addFlashAttribute("successMessage", "Utilisateur créé avec succès.");
            return "redirect:/admin/users";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("roles", RoleUtilisateur.values());
            model.addAttribute("typesClient", TypeClient.values());
            model.addAttribute("zones", zoneRepository.findAll());
            return "admin/user-form";
        }
    }

    @GetMapping("/{id}")
    public String showUserDetails(@PathVariable Long id, Model model) {
        UserResponse user = userService.findById(id);
        model.addAttribute("user", user);
        return "admin/user-detail";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        UserResponse user = userService.findById(id);

        UpdateUserRequest updateRequest = UpdateUserRequest.builder()
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .telephone(user.getTelephone())
                .actif(user.isActif())
                .roleUtilisateur(user.getRoleUtilisateur())
                .typeClient(user.getTypeClient())
                .raisonSociale(user.getRaisonSociale())
                .adresseFacturation(user.getAdresseFacturation())
                .numeroPermis(user.getNumeroPermis())
                .capaciteMaximale(user.getCapaciteMaximale())
                .zoneId(user.getZoneId())
                .niveauAcces(user.getNiveauAcces())
                .build();

        model.addAttribute("userId", id);
        model.addAttribute("userResponse", user);
        model.addAttribute("updateRequest", updateRequest);
        model.addAttribute("roles", RoleUtilisateur.values());
        model.addAttribute("typesClient", TypeClient.values());
        model.addAttribute("zones", zoneRepository.findAll());
        return "admin/user-form";
    }

    @PostMapping("/{id}")
    public String updateUser(
            @PathVariable Long id,
            @Valid @ModelAttribute("updateRequest") UpdateUserRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("userId", id);
            model.addAttribute("userResponse", userService.findById(id));
            model.addAttribute("roles", RoleUtilisateur.values());
            model.addAttribute("typesClient", TypeClient.values());
            model.addAttribute("zones", zoneRepository.findAll());
            return "admin/user-form";
        }

        try {
            userService.updateUser(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "Utilisateur mis à jour avec succès.");
            return "redirect:/admin/users/" + id;
        } catch (Exception e) {
            model.addAttribute("userId", id);
            model.addAttribute("userResponse", userService.findById(id));
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("roles", RoleUtilisateur.values());
            model.addAttribute("typesClient", TypeClient.values());
            model.addAttribute("zones", zoneRepository.findAll());
            return "admin/user-form";
        }
    }

    @PostMapping("/{id}/deactivate")
    public String deactivateUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.deactivateUser(id);
        redirectAttributes.addFlashAttribute("successMessage", "Utilisateur désactivé avec succès.");
        return "redirect:/admin/users";
    }
}
