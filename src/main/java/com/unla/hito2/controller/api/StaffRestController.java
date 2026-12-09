package com.unla.hito2.controller.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.unla.hito2.dto.staff.StaffDtoResponse;
import com.unla.hito2.service.StaffService;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/staff")
@Tag(name = "Staff", description = "API REST para registrar y buscar empleados")
public class StaffRestController {

    private StaffService staffService;

    public StaffRestController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping("/filtrar")
    public ResponseEntity<List<StaffDtoResponse>> filtrar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String apellido,
            @RequestParam(required = false) String dni,
            @RequestParam(required = false) String tipoEmpleado) {

        if (tipoEmpleado != null) {
            tipoEmpleado = tipoEmpleado.trim();

            if (!tipoEmpleado.equalsIgnoreCase("CAJERO")
                    && !tipoEmpleado.equalsIgnoreCase("COCINERO")) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Tipo de empleado inválido");
            }
        }
        tipoEmpleado = tipoEmpleado == null ? null : tipoEmpleado.toUpperCase();
        return ResponseEntity.ok(staffService.buscarStaffApiRest(nombre, apellido, dni, tipoEmpleado));
    }
}
