package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.request.AddressRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateUserRequest;
import com.TPE.GestionCommandeLivraison.dto.response.AddressResponse;
import com.TPE.GestionCommandeLivraison.dto.response.UserResponse;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.AdresseService;
import com.TPE.GestionCommandeLivraison.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/client")
@RequiredArgsConstructor
public class ClientWebController {

    private final AdresseService adresseService;
    private final UserService userService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping("/addresses")
    public String myAddresses(Model model) {
        Long currentClientId = currentUserProvider.getCurrentClientId();
        List<AddressResponse> addresses = adresseService.findByClient(currentClientId);

        model.addAttribute("addresses", addresses);
        model.addAttribute("addressRequest", new AddressRequest());
        return "client/my-addresses";
    }

    @PostMapping("/addresses")
    public String addAddress(
            @Valid @ModelAttribute("addressRequest") AddressRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long currentClientId = currentUserProvider.getCurrentClientId();

        if (bindingResult.hasErrors()) {
            model.addAttribute("addresses", adresseService.findByClient(currentClientId));
            return "client/my-addresses";
        }

        try {
            adresseService.create(currentClientId, request);
            redirectAttributes.addFlashAttribute("successMessage", "Adresse ajoutée avec succès.");
            return "redirect:/client/addresses";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("addresses", adresseService.findByClient(currentClientId));
            return "client/my-addresses";
        }
    }

    @GetMapping("/profile")
    public String myProfile(Model model) {
        Long currentClientId = currentUserProvider.getCurrentClientId();
        UserResponse user = userService.findById(currentClientId);

        UpdateUserRequest updateRequest = UpdateUserRequest.builder()
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .telephone(user.getTelephone())
                .actif(user.isActif())
                .typeClient(user.getTypeClient())
                .raisonSociale(user.getRaisonSociale())
                .adresseFacturation(user.getAdresseFacturation())
                .build();

        model.addAttribute("user", user);
        model.addAttribute("updateRequest", updateRequest);
        return "client/my-profile";
    }

    @PostMapping("/profile")
    public String updateProfile(
            @Valid @ModelAttribute("updateRequest") UpdateUserRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long currentClientId = currentUserProvider.getCurrentClientId();

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", userService.findById(currentClientId));
            return "client/my-profile";
        }

        try {
            userService.updateUser(currentClientId, request);
            redirectAttributes.addFlashAttribute("successMessage", "Profil mis à jour avec succès.");
            return "redirect:/client/profile";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("user", userService.findById(currentClientId));
            return "client/my-profile";
        }
    }
}
