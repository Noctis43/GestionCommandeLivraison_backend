package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.response.HistoryEntryResponse;
import com.TPE.GestionCommandeLivraison.service.HistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequestMapping("/admin/history")
@RequiredArgsConstructor
public class HistoryWebController {

    private final HistoryService historyService;

    @GetMapping
    public String showHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String acteur,
            Model model) {

        Page<HistoryEntryResponse> historyPage = historyService.findAll(PageRequest.of(page, size), debut, fin, type, acteur);

        model.addAttribute("historyPage", historyPage);
        model.addAttribute("debut", debut);
        model.addAttribute("fin", fin);
        model.addAttribute("type", type);
        model.addAttribute("acteur", acteur);

        return "admin/history";
    }
}
