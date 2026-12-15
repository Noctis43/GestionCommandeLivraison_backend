package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.request.NotifyClientRequest;
import com.TPE.GestionCommandeLivraison.dto.request.ResolveIncidentRequest;
import com.TPE.GestionCommandeLivraison.dto.response.IncidentResponse;
import com.TPE.GestionCommandeLivraison.dto.response.NotifyClientResponse;
import com.TPE.GestionCommandeLivraison.enumeration.ActionResolutionIncident;
import com.TPE.GestionCommandeLivraison.enumeration.CanalNotification;
import com.TPE.GestionCommandeLivraison.enumeration.StatutIncident;
import com.TPE.GestionCommandeLivraison.service.IncidentService;
import com.TPE.GestionCommandeLivraison.service.NotifyClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/livraison/incidents")
@RequiredArgsConstructor
public class IncidentWebController {

    private final IncidentService incidentService;
    private final NotifyClientService notifyClientService;

    @GetMapping
    public String listIncidents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) StatutIncident statut,
            Model model) {

        Page<IncidentResponse> incidentsPage = incidentService.findAll(PageRequest.of(page, size), statut);
        model.addAttribute("incidentsPage", incidentsPage);
        model.addAttribute("statut", statut);
        model.addAttribute("statuts", StatutIncident.values());
        return "responsable-livraison/incidents-list";
    }

    @GetMapping("/{id}")
    public String incidentDetail(@PathVariable Long id, Model model) {
        IncidentResponse incident = incidentService.findById(id);
        model.addAttribute("incident", incident);
        model.addAttribute("resolveRequest", new ResolveIncidentRequest());
        model.addAttribute("actionsResolution", ActionResolutionIncident.values());
        return "responsable-livraison/incident-detail";
    }

    @PostMapping("/{id}/take-in-charge")
    public String takeInCharge(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            incidentService.takeInCharge(id);
            redirectAttributes.addFlashAttribute("successMessage", "Incident pris en charge avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/livraison/incidents/" + id;
    }

    @PostMapping("/{id}/resolve")
    public String resolveIncident(
            @PathVariable Long id,
            @ModelAttribute ResolveIncidentRequest resolveRequest,
            RedirectAttributes redirectAttributes) {
        try {
            incidentService.resolve(id, resolveRequest);
            redirectAttributes.addFlashAttribute("successMessage", "Incident résolu avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/livraison/incidents/" + id;
    }

    @PostMapping("/{id}/close")
    public String closeIncident(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            incidentService.close(id);
            redirectAttributes.addFlashAttribute("successMessage", "Incident clôturé avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/livraison/incidents/" + id;
    }

    @GetMapping("/{id}/contact-client")
    public String contactClientForm(@PathVariable Long id, Model model) {
        IncidentResponse incident = incidentService.findById(id);
        NotifyClientRequest notifyRequest = NotifyClientRequest.builder()
                .message("Bonjour, concernant l'incident " + incident.getType() + " sur votre commande " + incident.getCommandeNumero() + " : ")
                .canal(CanalNotification.EMAIL)
                .build();

        model.addAttribute("incident", incident);
        model.addAttribute("notifyRequest", notifyRequest);
        model.addAttribute("canaux", CanalNotification.values());
        return "responsable-livraison/contact-client";
    }

    @PostMapping("/{id}/contact-client")
    public String contactClient(
            @PathVariable Long id,
            @ModelAttribute NotifyClientRequest notifyRequest,
            RedirectAttributes redirectAttributes) {
        try {
            IncidentResponse incident = incidentService.findById(id);
            NotifyClientResponse response = notifyClientService.notify(incident.getCommandeId(), notifyRequest);
            if ("SUCCES".equalsIgnoreCase(response.getStatutEnvoi())) {
                redirectAttributes.addFlashAttribute("successMessage", "Notification envoyée au client avec succès.");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Échec de l'envoi de la notification au client.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/livraison/incidents/" + id;
    }
}
