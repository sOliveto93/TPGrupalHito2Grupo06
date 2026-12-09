package com.unla.hito2.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Datos del plato registrado")
public class PlatoResponseDto {

    @Schema(description = "ID del plato", example = "1")
    private Long id;

    @Schema(description = "Nombre del plato", example = "Empanadas")
    private String nombre;

    @Schema(description = "Precio de venta", example = "1700.00")
    private BigDecimal precio;

    @Schema(description = "Costo de Produccion", example = "700.00")
    private BigDecimal costo;

    @Schema(description = "Indica si el plato esta activo", example = "true")
    private boolean activo;

    @Schema(description = "ID de la unidad de venta asociada", example = "2")
    private Long unidadVentaId;

}
