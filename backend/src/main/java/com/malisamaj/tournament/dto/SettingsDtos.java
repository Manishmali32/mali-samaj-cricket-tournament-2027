
package com.malisamaj.tournament.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class SettingsDtos {

    private SettingsDtos() {
    }

    public record Settings(
            String tournamentDate,
            String tournamentLocation,
            boolean registrationOpen,
            int registrationFee,
            String rules,
            String upiId,
            String receiverName,
            String qrImageUrl
    ) {
    }

    public record SettingsUpdateRequest(

            @NotBlank(message = "Tournament date is required")
            @Size(max = 100)
            String tournamentDate,

            @NotBlank(message = "Tournament location is required")
            @Size(max = 150)
            String tournamentLocation,

            @NotNull(message = "Registration open/closed is required")
            Boolean registrationOpen,

            @NotBlank(message = "Rules cannot be empty")
            @Size(max = 5000)
            String rules,

            @Size(max = 100)
            String upiId,

          @Size(max = 150)
         String receiverName,

        @Size(max = 1000)
         String qrImageUrl
    ) {
    }
}
