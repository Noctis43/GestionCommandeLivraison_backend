package com.TPE.GestionCommandeLivraison.dto.request;

import com.TPE.GestionCommandeLivraison.enumeration.CanalNotification;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotifyClientRequest {

    @NotBlank(message = "Le message est obligatoire.")
    private String message;

    @NotNull(message = "Le canal de notification est obligatoire.")
    private CanalNotification canal;
}
