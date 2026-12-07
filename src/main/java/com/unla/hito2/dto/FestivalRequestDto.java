package com.unla.hito2.dto;

import java.time.LocalDate;

import com.unla.hito2.Enum.Temporada;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(name = "FestivalRequest", description = "Datos requeridos para dar de alta un festival")
public record FestivalRequestDto(

        @Schema(description = "Nombre del festival", example = "Festival de Otoño 2026")
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @Schema(description = "Temporada del festival. Valores permitidos: OTONIO, INVIERNO, PRIMAVERA, VERANO", example = "OTONIO")
        @NotNull(message = "La temporada es obligatoria")
        Temporada temporada,

        @Schema(description = "Fecha de inicio del festival (formato ISO-8601)", example = "2026-04-01")
        @NotNull(message = "La fecha de inicio es obligatoria")
        LocalDate fechaInicio,

        @Schema(description = "Fecha de fin del festival (formato ISO-8601). Debe ser igual o posterior a la fecha de inicio", example = "2026-04-10")
        @NotNull(message = "La fecha de fin es obligatoria")
        LocalDate fechaFin,

        @Schema(description = "ID de la configuración de costos asociada al festival", example = "7")
        @NotNull(message = "El ID de costos es obligatorio")
        Long costosId
) {
}
