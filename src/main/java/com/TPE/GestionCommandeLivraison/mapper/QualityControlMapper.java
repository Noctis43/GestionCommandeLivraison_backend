package com.TPE.GestionCommandeLivraison.mapper;

import com.TPE.GestionCommandeLivraison.dto.response.QualityControlQueueItemResponse;
import com.TPE.GestionCommandeLivraison.dto.response.QualityControlResponse;
import com.TPE.GestionCommandeLivraison.entity.CommandeTextile;
import com.TPE.GestionCommandeLivraison.entity.ControleQualite;
import com.TPE.GestionCommandeLivraison.entity.EtapeProduction;
import com.TPE.GestionCommandeLivraison.enumeration.TypeEtape;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class QualityControlMapper {

    public QualityControlResponse toResponse(ControleQualite cq) {
        if (cq == null) {
            return null;
        }

        String numero = cq.getCommandeTextile() != null ? cq.getCommandeTextile().getNumero() : null;
        Long commandeId = cq.getCommandeTextile() != null ? cq.getCommandeTextile().getId() : null;

        return QualityControlResponse.builder()
                .id(cq.getId())
                .resultat(cq.getResultat())
                .dateControle(cq.getDateControle())
                .commentaire(cq.getCommentaire())
                .commandeTextileNumero(numero)
                .commandeTextileId(commandeId)
                .build();
    }

    public QualityControlQueueItemResponse toQueueItem(CommandeTextile cmd) {
        if (cmd == null) {
            return null;
        }

        String clientNom = null;
        if (cmd.getClient() != null) {
            clientNom = cmd.getClient().getPrenom() + " " + cmd.getClient().getNom();
        }

        LocalDate dateFinFinition = null;
        if (cmd.getEtapesProduction() != null) {
            for (EtapeProduction etape : cmd.getEtapesProduction()) {
                if (etape.getType() == TypeEtape.FINITION) {
                    dateFinFinition = etape.getDateFinReelle() != null ? etape.getDateFinReelle() : etape.getDateFinPrevue();
                    break;
                }
            }
        }

        return QualityControlQueueItemResponse.builder()
                .commandeTextileId(cmd.getId())
                .numero(cmd.getNumero())
                .clientNom(clientNom)
                .priorite(cmd.getPriorite())
                .dateFinFinition(dateFinFinition)
                .build();
    }
}
