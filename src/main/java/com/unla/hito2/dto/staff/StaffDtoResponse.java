package com.unla.hito2.dto.staff;

import java.time.LocalDate;

import com.unla.hito2.Enum.Turno;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StaffDtoResponse {
    private Long id;
    
    private String name;
   
    private String apellido;
   
    private String dni;
   
    private LocalDate fechaNac;
    
    private LocalDate fechaIngreso;
    
    private String tipoEmpleado;
   
    private String email;

}
