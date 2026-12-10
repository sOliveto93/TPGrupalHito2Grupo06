package com.unla.hito2.controller.api;


import com.unla.hito2.service.PlatoService;
import com.unla.hito2.service.UnidadDeVentaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.unla.hito2.dto.AltaPlatoDto;
import com.unla.hito2.dto.PlatoRequestDto;
import com.unla.hito2.dto.PlatoResponseDto;
import com.unla.hito2.entity.Plato;
import com.unla.hito2.entity.UnidadDeVenta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/platos")
@Tag(name="Platos",description = "API REST para registrar y buscar platos")
public class PlatoRestController {

    private final PlatoService platoService;
    private final UnidadDeVentaService unidadDeVentaService;

    public PlatoRestController(
            PlatoService platoService,
            UnidadDeVentaService unidadDeVentaService){

        this.platoService = platoService;
        this.unidadDeVentaService = unidadDeVentaService;

    }

    @Operation(summary = "Registrar un plato")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Plato registrado correctamente",
                    content = @io.swagger.v3.oas.annotations.media.Content(
                            schema = @Schema(implementation = PlatoResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o regla de negocio incumplida"),
            @ApiResponse(responseCode = "404", description = "No se encontró la unidad de venta")
    })
    @PostMapping
    public ResponseEntity<?> registrarPlato(
            @Valid @RequestBody PlatoRequestDto request) {

        UnidadDeVenta unidad;
        try {
            unidad = unidadDeVentaService.buscarPorId(request.getUnidadVentaId());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "No se encontró la unidad de venta"));
        }

        AltaPlatoDto altaDto = new AltaPlatoDto();
        altaDto.setNombre(request.getNombre());
        altaDto.setPrecio(request.getPrecio());
        altaDto.setCosto(request.getCosto());

        try {
            Plato plato = platoService.registrarPlato(altaDto, unidad);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(convertirARespuesta(plato));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    private PlatoResponseDto convertirARespuesta(Plato plato) {
        PlatoResponseDto respuesta = new PlatoResponseDto();
        respuesta.setId(plato.getId());
        respuesta.setNombre(plato.getNombre());
        respuesta.setPrecio(plato.getPrecio());
        respuesta.setCosto(plato.getCosto());
        respuesta.setActivo(plato.isActivo());
        respuesta.setUnidadVentaId(plato.getUnidadDeVenta().getId());
        return respuesta;
    }

    @Operation(
            summary = "Buscar platos por criterios",
            description = "Busca platos aplicando los filtros opcionales indicados.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Búsqueda realizada correctamente",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(
                                    schema = @Schema(implementation = PlatoResponseDto.class)))),
            @ApiResponse(responseCode = "400", description = "El precio mínimo supera al precio máximo")
    })
    @GetMapping("/buscar")
    public ResponseEntity<?> buscarPlatos(
            @Parameter(description = "Nombre parcial del plato", example = "Empanadas")
            @RequestParam(required = false) String nombre,

            @Parameter(description = "Precio mínimo, inclusive", example = "1000.00")
            @RequestParam(required = false) BigDecimal precioMin,

            @Parameter(description = "Precio máximo, inclusive", example = "3000.00")
            @RequestParam(required = false) BigDecimal precioMax,

            @Parameter(description = "ID de la unidad de venta", example = "1")
            @RequestParam(required = false) Long unidadVentaId,

            @Parameter(description = "Estado activo del plato", example = "true")
            @RequestParam(required = false) Boolean activo) {

        try {
            List<PlatoResponseDto> resultado = platoService.buscarPorCriterios(
                            nombre, precioMin, precioMax, unidadVentaId, activo)
                    .stream()
                    .map(this::convertirARespuesta)
                    .toList();

            return ResponseEntity.ok(resultado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

}
