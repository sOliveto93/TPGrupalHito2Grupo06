package com.unla.hito2.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Datos necesarios para registrar un plato")
public class PlatoRequestDto {

    @Schema(description = "Nombre del Plato", example = "Empanadas")
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @Schema(description = "Precio de venta", example = "1500.00")
    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor que cero")
    private BigDecimal precio;

    @Schema(description = "Costo de Producción", example = "700.00")
    @NotNull(message = "El costo es obligatorio")
    @DecimalMin(value = "0.0", message = "El costo no puede ser negativo")
    private BigDecimal costo;

    @Schema(description = "ID de la unidad de venta", example = "1")
    @NotNull(message = "La unidad de venta es obligatoria")
    @Positive(message = "El ID de la unidad debe ser positivo")
    private Long unidadVentaId;


}
