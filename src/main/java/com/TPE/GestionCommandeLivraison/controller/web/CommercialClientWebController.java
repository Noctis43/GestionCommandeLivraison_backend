package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.request.CreateUserRequest;
import com.TPE.GestionCommandeLivraison.dto.response.UserResponse;
import com.TPE.GestionCommandeLivraison.enumeration.TypeClient;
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
@RequestMapping("/commercial/clients")
@RequiredArgsConstructor
public class CommercialClientWebController {

    private final UserService userService;

    @GetMapping
    public String listClients(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Page<UserResponse> clientsPage = userService.searchClients(search, PageRequest.of(page, size));
        model.addAttribute("clientsPage", clientsPage);
        model.addAttribute("search", search);
        return "commercial/clients-list";
    }

    @GetMapping("/new")
    public String showCreateClientForm(Model model) {
        CreateUserRequest userRequest = new CreateUserRequest();
        userRequest.setTypeUtilisateur("CLIENT");

        model.addAttribute("clientRequest", userRequest);
        model.addAttribute("typesClient", TypeClient.values());
        return "commercial/client-form";
    }

    @PostMapping("/new")
    public String createClient(
            @Valid @ModelAttribute("clientRequest") CreateUserRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        request.setTypeUtilisateur("CLIENT");

        if (bindingResult.hasErrors()) {
            model.addAttribute("typesClient", TypeClient.values());
            return "commercial/client-form";
        }

        try {
            userService.createUser(request);
            redirectAttributes.addFlashAttribute("successMessage", "Client créé avec succès.");
            return "redirect:/commercial/clients";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("typesClient", TypeClient.values());
            return "commercial/client-form";
        }
    }
}
