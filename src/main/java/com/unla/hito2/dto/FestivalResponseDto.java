package com.unla.hito2.dto;

import java.time.LocalDate;

import com.unla.hito2.Enum.Temporada;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "FestivalResponse", description = "Datos de un festival registrado")
public record FestivalResponseDto(

        @Schema(description = "ID del festival", example = "1")
        Long id,

        @Schema(description = "Nombre del festival", example = "Festival de Otoño 2026")
        String nombre,

        @Schema(description = "Temporada del festival", example = "OTONIO")
        Temporada temporada,

        @Schema(description = "Fecha de inicio del festival", example = "2026-04-01")
        LocalDate fechaInicio,

        @Schema(description = "Fecha de fin del festival", example = "2026-04-10")
        LocalDate fechaFin,

        @Schema(description = "ID de la configuración de costos asociada", example = "1")
        Long costosId
) {
}
