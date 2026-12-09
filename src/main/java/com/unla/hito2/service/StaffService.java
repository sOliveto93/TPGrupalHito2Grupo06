package com.unla.hito2.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.unla.hito2.dto.staff.StaffDtoResponse;
import com.unla.hito2.entity.Cajero;
import com.unla.hito2.entity.Cocinero;
import com.unla.hito2.entity.Staff;
import com.unla.hito2.repository.StaffRepository;

@Service
public class StaffService {

    private StaffRepository staffRepository;

    public StaffService(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    public List<StaffDtoResponse> buscarStaffApiRest(String nombre,
            String apellido,
            String dni,
            String tipoEmpleado) {
        List<Staff> lista = staffRepository.buscarStaffApiRest(
                nombre,
                apellido,
                dni,
                tipoEmpleado);
        List<StaffDtoResponse> listaDto = new ArrayList();
        for (Staff staff : lista) {

            StaffDtoResponse dto = new StaffDtoResponse();

            dto.setId(staff.getId());
            dto.setName(staff.getName());
            dto.setApellido(staff.getApellido());
            dto.setDni(staff.getDni());
            dto.setFechaNac(staff.getFechaNac());
            dto.setFechaIngreso(staff.getFechaIngreso());
            if (staff instanceof Cajero) {
                dto.setTipoEmpleado("CAJERO");
            } else if (staff instanceof Cocinero) {
                dto.setTipoEmpleado("COCINERO");
            }
            listaDto.add(dto);
        }
        return listaDto;
    }
}
