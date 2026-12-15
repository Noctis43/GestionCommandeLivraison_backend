package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.response.HistoryEntryResponse;
import com.TPE.GestionCommandeLivraison.entity.HistoriqueEtape;
import com.TPE.GestionCommandeLivraison.entity.HistoriqueStatut;
import com.TPE.GestionCommandeLivraison.repository.HistoriqueEtapeRepository;
import com.TPE.GestionCommandeLivraison.repository.HistoriqueStatutRepository;
import com.TPE.GestionCommandeLivraison.service.HistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HistoryServiceImpl implements HistoryService {

    private final HistoriqueEtapeRepository historiqueEtapeRepository;
    private final HistoriqueStatutRepository historiqueStatutRepository;

    @Override
    public Page<HistoryEntryResponse> findAll(Pageable pageable, LocalDate debut, LocalDate fin, String type, String acteur) {
        LocalDateTime startDt = (debut != null) ? debut.atStartOfDay() : null;
        LocalDateTime endDt = (fin != null) ? fin.atTime(23, 59, 59) : null;

        List<HistoryEntryResponse> entries = new ArrayList<>();

        if (type == null || type.isBlank() || "ETAPE_WORKFLOW".equalsIgnoreCase(type)) {
            Page<HistoriqueEtape> etapes = historiqueEtapeRepository.findByFilters(startDt, endDt, acteur, Pageable.unpaged());
            for (HistoriqueEtape he : etapes.getContent()) {
                String ref = "N/A";
                if (he.getEtapeWorkflow() != null && he.getEtapeWorkflow().getCommandeTextile() != null) {
                    ref = he.getEtapeWorkflow().getCommandeTextile().getNumero();
                }

                String actorName = (he.getAuteur() != null)
                        ? (he.getAuteur().getPrenom() + " " + he.getAuteur().getNom())
                        : "Système";

                entries.add(HistoryEntryResponse.builder()
                        .id(he.getId())
                        .type("ETAPE_WORKFLOW")
                        .date(he.getDateChangement())
                        .acteur(actorName)
                        .ancienStatut(he.getAncienStatut() != null ? he.getAncienStatut().name() : "-")
                        .nouveauStatut(he.getNouveauStatut().name())
                        .commentaire(he.getCommentaire())
                        .referenceCommande(ref)
                        .build());
            }
        }

        if (type == null || type.isBlank() || "STATUT_COMMANDE".equalsIgnoreCase(type)) {
            Page<HistoriqueStatut> statuts = historiqueStatutRepository.findByFilters(startDt, endDt, acteur, Pageable.unpaged());
            for (HistoriqueStatut hs : statuts.getContent()) {
                String ref = (hs.getCommande() != null) ? hs.getCommande().getNumero() : "N/A";
                String actorName = (hs.getActeur() != null) ? hs.getActeur() : "Système";

                entries.add(HistoryEntryResponse.builder()
                        .id(hs.getId())
                        .type("STATUT_COMMANDE")
                        .date(hs.getDateChangement())
                        .acteur(actorName)
                        .ancienStatut(hs.getStatutPrecedent() != null ? hs.getStatutPrecedent().name() : "-")
                        .nouveauStatut(hs.getNouveauStatut().name())
                        .commentaire(hs.getCommentaire())
                        .referenceCommande(ref)
                        .build());
            }
        }

        entries.sort(Comparator.comparing(HistoryEntryResponse::getDate, Comparator.nullsLast(Comparator.reverseOrder())));

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), entries.size());

        List<HistoryEntryResponse> pageContent = (start <= entries.size())
                ? entries.subList(start, end)
                : List.of();

        return new PageImpl<>(pageContent, pageable, entries.size());
    }
}
