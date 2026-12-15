package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.request.ClientRegisterRequest;
import com.TPE.GestionCommandeLivraison.enumeration.TypeClient;
import com.TPE.GestionCommandeLivraison.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class RegisterWebController {

    private final UserService userService;

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new ClientRegisterRequest());
        }
        model.addAttribute("typesClient", TypeClient.values());
        return "register";
    }

    @PostMapping("/register")
    public String registerClient(
            @Valid @ModelAttribute("registerRequest") ClientRegisterRequest registerRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("typesClient", TypeClient.values());
            return "register";
        }

        try {
            userService.registerClient(registerRequest);
            redirectAttributes.addFlashAttribute("successMessage", "Votre compte client a été créé avec succès ! Vous pouvez maintenant vous connecter.");
            return "redirect:/login?registered";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("typesClient", TypeClient.values());
            return "register";
        }
    }
}
