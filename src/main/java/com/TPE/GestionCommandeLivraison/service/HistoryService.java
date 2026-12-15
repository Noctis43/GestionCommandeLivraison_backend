package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.response.HistoryEntryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface HistoryService {

    Page<HistoryEntryResponse> findAll(Pageable pageable, LocalDate debut, LocalDate fin, String type, String acteur);
}
