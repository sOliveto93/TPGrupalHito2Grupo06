package com.unla.hito2.controller.api;

import com.unla.hito2.Enum.Temporada;
import com.unla.hito2.dto.FestivalRequestDto;
import com.unla.hito2.dto.FestivalResponseDto;
import com.unla.hito2.service.FestivalService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/festivales")
@Tag(name = "Festivales", description = "API REST para la gestión y consulta de festivales")
public class FestivalRestController {

    private final FestivalService festivalService;

    public FestivalRestController(FestivalService festivalService) {
        this.festivalService = festivalService;
    }

    @Operation(
            summary = "Dar de alta un festival",
            description = "Crea un nuevo festival asociado a una configuración de costos existente. "
                    + "Valida que la fecha de inicio no sea posterior a la fecha de fin y que el ID de costos exista."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Festival creado correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = FestivalResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida (errores de validación o de negocio)",
                    content = @Content(mediaType = "application/json"))
    })
    @PostMapping
    public ResponseEntity<?> crearFestival(@Valid @RequestBody FestivalRequestDto request) {
        try {
            FestivalResponseDto creado = festivalService.crearFestival(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(creado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @Operation(
            summary = "Actualizar un festival existente",
            description = "Actualiza los datos de un festival por su ID. "
                    + "Valida que la fecha de inicio no sea posterior a la fecha de fin, que el festival exista, "
                    + "que la configuración de costos exista y que no esté asignada a otro festival."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Festival actualizado correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = FestivalResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida (errores de validación o de negocio)",
                    content = @Content(mediaType = "application/json"))
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarFestival(
            @Parameter(description = "ID del festival a actualizar", example = "1", required = true)
            @PathVariable Long id,
            @Valid @RequestBody FestivalRequestDto request) {
        try {
            FestivalResponseDto actualizado = festivalService.actualizarFestival(id, request);
            return ResponseEntity.ok(actualizado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @Operation(
            summary = "Buscar festivales por criterios",
            description = "Devuelve una lista de festivales que coinciden con los filtros opcionales indicados. "
                    + "Si no se envía ningún filtro, devuelve todos los festivales."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Búsqueda realizada correctamente",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = FestivalResponseDto.class)))),
            @ApiResponse(responseCode = "400", description = "Parámetros de búsqueda inválidos",
                    content = @Content(mediaType = "application/json"))
    })
    @GetMapping("/buscar")
    public ResponseEntity<?> buscarFestivales(
            @Parameter(description = "Nombre del festival (búsqueda parcial, sin distinguir mayúsculas/minúsculas)",
                    example = "Otoño")
            @RequestParam(required = false) String nombre,

            @Parameter(description = "Temporada exacta del festival",
                    example = "OTONIO",
                    schema = @Schema(implementation = Temporada.class))
            @RequestParam(required = false) Temporada temporada,

            @Parameter(description = "Fecha desde la cual se buscan festivales (inclusive, formato ISO-8601). "
                    + "Devuelve festivales cuya fecha de fin sea igual o posterior a esta fecha.",
                    example = "2026-01-01")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,

            @Parameter(description = "Fecha hasta la cual se buscan festivales (inclusive, formato ISO-8601). "
                    + "Devuelve festivales cuya fecha de inicio sea igual o anterior a esta fecha.",
                    example = "2026-12-31")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta) {
        try {
            List<FestivalResponseDto> resultado = festivalService.buscarFestivales(nombre, temporada, fechaDesde, fechaHasta);
            return ResponseEntity.ok(resultado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleJsonParseError(HttpMessageNotReadableException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Formato de JSON inválido o temporada incorrecta. Valores permitidos: PRIMAVERA, VERANO, OTONIO, INVIERNO."));
    }

}
