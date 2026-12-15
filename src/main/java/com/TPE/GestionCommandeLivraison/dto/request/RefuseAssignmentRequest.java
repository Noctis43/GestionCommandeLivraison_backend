package com.TPE.GestionCommandeLivraison.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefuseAssignmentRequest {

    private String commentaire;
}
