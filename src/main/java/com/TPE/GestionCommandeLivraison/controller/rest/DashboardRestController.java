package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.response.AdminDashboardResponse;
import com.TPE.GestionCommandeLivraison.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardRestController {

    private final DashboardService dashboardService;

    @GetMapping("/admin")
    @PreAuthorize(ApiRoles.ADMIN)
    public AdminDashboardResponse getAdminDashboard() {
        return dashboardService.getDashboard();
    }
}
