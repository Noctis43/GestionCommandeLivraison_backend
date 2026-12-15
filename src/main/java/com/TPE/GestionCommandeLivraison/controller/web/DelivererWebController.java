package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.request.CreateUserRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateDelivererRequest;
import com.TPE.GestionCommandeLivraison.dto.request.VehicleRequest;
import com.TPE.GestionCommandeLivraison.dto.request.ZoneRequest;
import com.TPE.GestionCommandeLivraison.dto.response.DelivererResponse;
import com.TPE.GestionCommandeLivraison.dto.response.VehicleResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ZoneResponse;
import com.TPE.GestionCommandeLivraison.enumeration.StatutLivreur;
import com.TPE.GestionCommandeLivraison.enumeration.TypeVehicule;
import com.TPE.GestionCommandeLivraison.service.DelivererService;
import com.TPE.GestionCommandeLivraison.service.VehicleService;
import com.TPE.GestionCommandeLivraison.service.ZoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/livraison")
@RequiredArgsConstructor
public class DelivererWebController {

    private final DelivererService delivererService;
    private final VehicleService vehicleService;
    private final ZoneService zoneService;

    // Livreurs
    @GetMapping("/deliverers")
    public String listDeliverers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) StatutLivreur statut,
            Model model) {

        Page<DelivererResponse> deliverersPage = delivererService.findAll(PageRequest.of(page, size), statut);
        model.addAttribute("deliverersPage", deliverersPage);
        model.addAttribute("statut", statut);
        model.addAttribute("statuts", StatutLivreur.values());
        return "responsable-livraison/deliverers-list";
    }

    @GetMapping("/deliverers/new")
    public String newDelivererForm(Model model) {
        CreateUserRequest userRequest = CreateUserRequest.builder()
                .typeUtilisateur("LIVREUR")
                .capaciteMaximale(100.0)
                .build();

        List<VehicleResponse> vehicles = vehicleService.findAllList();
        List<ZoneResponse> zones = zoneService.findAllList();

        model.addAttribute("userRequest", userRequest);
        model.addAttribute("vehicles", vehicles);
        model.addAttribute("zones", zones);
        return "responsable-livraison/deliverer-form";
    }

    @PostMapping("/deliverers/new")
    public String createDeliverer(@ModelAttribute CreateUserRequest userRequest, RedirectAttributes redirectAttributes) {
        try {
            delivererService.create(userRequest);
            redirectAttributes.addFlashAttribute("successMessage", "Livreur créé avec succès.");
            return "redirect:/livraison/deliverers";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/livraison/deliverers/new";
        }
    }

    @GetMapping("/deliverers/{id}/edit")
    public String editDelivererForm(@PathVariable Long id, Model model) {
        DelivererResponse deliverer = delivererService.findById(id);
        UpdateDelivererRequest updateRequest = UpdateDelivererRequest.builder()
                .numeroPermis(deliverer.getNumeroPermis())
                .vehiculeId(deliverer.getVehiculeId())
                .zoneId(deliverer.getZoneId())
                .capaciteMaximale(deliverer.getCapaciteMaximale())
                .build();

        List<VehicleResponse> vehicles = vehicleService.findAllList();
        List<ZoneResponse> zones = zoneService.findAllList();

        model.addAttribute("deliverer", deliverer);
        model.addAttribute("updateRequest", updateRequest);
        model.addAttribute("vehicles", vehicles);
        model.addAttribute("zones", zones);
        return "responsable-livraison/deliverer-form";
    }

    @PostMapping("/deliverers/{id}/edit")
    public String updateDeliverer(
            @PathVariable Long id,
            @ModelAttribute UpdateDelivererRequest updateRequest,
            RedirectAttributes redirectAttributes) {
        try {
            delivererService.update(id, updateRequest);
            redirectAttributes.addFlashAttribute("successMessage", "Livreur mis à jour avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/livraison/deliverers";
    }

    // Véhicules
    @GetMapping("/vehicles")
    public String listVehicles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Page<VehicleResponse> vehiclesPage = vehicleService.findAll(PageRequest.of(page, size));
        model.addAttribute("vehiclesPage", vehiclesPage);
        model.addAttribute("vehicleRequest", new VehicleRequest());
        model.addAttribute("typesVehicule", TypeVehicule.values());
        return "responsable-livraison/vehicles-list";
    }

    @PostMapping("/vehicles")
    public String createVehicle(@ModelAttribute VehicleRequest vehicleRequest, RedirectAttributes redirectAttributes) {
        try {
            vehicleService.create(vehicleRequest);
            redirectAttributes.addFlashAttribute("successMessage", "Véhicule créé avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/livraison/vehicles";
    }

    // Zones
    @GetMapping("/zones")
    public String listZones(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Page<ZoneResponse> zonesPage = zoneService.findAll(PageRequest.of(page, size));
        model.addAttribute("zonesPage", zonesPage);
        model.addAttribute("zoneRequest", new ZoneRequest());
        return "responsable-livraison/zones-list";
    }

    @PostMapping("/zones")
    public String createZone(@ModelAttribute ZoneRequest zoneRequest, RedirectAttributes redirectAttributes) {
        try {
            zoneService.create(zoneRequest);
            redirectAttributes.addFlashAttribute("successMessage", "Zone créée avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/livraison/zones";
    }
}
