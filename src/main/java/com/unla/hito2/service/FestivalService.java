package com.unla.hito2.service;

import com.unla.hito2.Enum.Temporada;
import com.unla.hito2.dto.FestivalDto;
import com.unla.hito2.dto.FestivalRequestDto;
import com.unla.hito2.dto.FestivalResponseDto;
import com.unla.hito2.entity.Costos;
import com.unla.hito2.entity.Festival;
import com.unla.hito2.repository.CostosRepository;
import com.unla.hito2.repository.FestivalRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class FestivalService {

    private final FestivalRepository festivalRepository;
    private final CostosRepository costosRepository;

    public FestivalService(FestivalRepository festivalRepository, CostosRepository costosRepository) {
        this.festivalRepository = festivalRepository;
        this.costosRepository = costosRepository;
    }

    public List<FestivalDto> traerActivosYProximos() {
        LocalDate hoy = LocalDate.now();

        List<Festival> lista = festivalRepository.findByFechaFinGreaterThanEqualOrderByFechaInicioAsc(hoy);

        List<FestivalDto> dtos = new ArrayList<>();

        for (Festival festival : lista) {
            FestivalDto dto = festivalToDto(festival);

            dtos.add(dto);
        }

        return dtos;
    }

    public List<FestivalDto> buscarEntreFechas(LocalDate inicio, LocalDate fin) {

        if (inicio != null && fin != null && inicio.isAfter(fin)) {
            throw new IllegalArgumentException(
                    "La fecha de inicio no puede ser posterior a la fecha de fin");
        }

        List<Festival> lista = festivalRepository.buscarEntreFechas(inicio, fin);
        List<FestivalDto> dtos = new ArrayList<>();

        for (Festival festival : lista) {
            dtos.add(festivalToDto(festival));
        }

        return dtos;
    }

    public List<FestivalDto> traerTodos() {
        List<Festival> lista = festivalRepository.findAll();
        List<FestivalDto> dtos = new ArrayList<>();

        for (Festival festival : lista) {
            dtos.add(festivalToDto(festival));
        }

        return dtos;
    }
    public FestivalDto treaerPorId(Long id){
        Festival festival=festivalRepository.findById(id).orElseThrow(()-> new IllegalArgumentException("No se encontro festival con el id ->" + id));
        return festivalToDto(festival);
    }
    public FestivalDto traerFestivalPorId(Long id) {
        Festival festival = festivalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró un festival con id: " + id));

        return festivalToDto(festival);
    }

    public FestivalDto festivalToDto(Festival festival) {
        if (festival.getFechaInicio() != null && festival.getFechaFin() != null
                && festival.getFechaInicio().isAfter(festival.getFechaFin())) {
            throw new IllegalArgumentException("El período del festival es inválido: la fecha de inicio debe ser anterior o igual a la fecha de fin.");
        }
        FestivalDto dto = new FestivalDto();
        LocalDate hoy = LocalDate.now();
        dto.setId(festival.getId());
        dto.setNombre(festival.getNombre());
        dto.setTemporada(festival.getTemporada());
        dto.setFechaInicio(festival.getFechaInicio());
        dto.setFechaFin(festival.getFechaFin());

        if (hoy.isBefore(festival.getFechaInicio())) {
            dto.setEstado("PRÓXIMO");
        } else if (!hoy.isAfter(festival.getFechaFin())) {
            dto.setEstado("ACTIVO");
        } else {
            dto.setEstado("FINALIZADO");
        }
        return dto;
    }

    public List<FestivalDto> filtrarFestivales(
            String nombre,
            String temporada,
            String estado,
            LocalDate fechaInicio,
            LocalDate fechaFin) {

        if (fechaInicio != null && fechaFin != null
                && fechaInicio.isAfter(fechaFin)) {
            throw new IllegalArgumentException(
                    "La fecha de inicio no puede ser posterior a la fecha de fin");
        }

        if (nombre != null) {
            nombre = nombre.trim();
            if (nombre.isEmpty()) {
                nombre = null;
            }
        }

        if (temporada != null) {
            temporada = temporada.trim();
            if (temporada.isEmpty()) {
                temporada = null;
            }
        }

        List<Festival> festivales = festivalRepository.filtrarFestivales(
                nombre, temporada, fechaInicio, fechaFin);

        List<FestivalDto> resultado = new ArrayList<>();

        for (Festival festival : festivales) {
            FestivalDto dto = festivalToDto(festival);
            // filtramos aca porque esto es un parametro calculado
            if (estado == null || estado.isBlank()
                    || estado.equals(dto.getEstado())) {
                resultado.add(dto);
            }
        }

        return resultado;
    }

    // ==================== API REST (Hito 3) ====================

    @Transactional
    public FestivalResponseDto crearFestival(FestivalRequestDto request) {
        if (request.fechaInicio() == null || request.fechaFin() == null) {
            throw new IllegalArgumentException("Las fechas de inicio y fin son obligatorias");
        }
        if (request.fechaInicio().isAfter(request.fechaFin())) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin");
        }

        Costos costos = costosRepository.findById(request.costosId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la configuración de costos con id: " + request.costosId()));

        Festival festival = new Festival();
        festival.setNombre(request.nombre());
        festival.setTemporada(request.temporada());
        festival.setFechaInicio(request.fechaInicio());
        festival.setFechaFin(request.fechaFin());
        festival.setCostos(costos);

        Festival guardado = festivalRepository.save(festival);
        return toFestivalResponseDto(guardado);
    }

    @Transactional
    public FestivalResponseDto actualizarFestival(Long id, FestivalRequestDto request) {
        Festival festival = festivalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el festival con id: " + id));

        if (request.fechaInicio() == null || request.fechaFin() == null) {
            throw new IllegalArgumentException("Las fechas de inicio y fin son obligatorias");
        }
        if (request.fechaInicio().isAfter(request.fechaFin())) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin");
        }

        if (request.costosId() == null) {
            throw new IllegalArgumentException("El ID de costos es obligatorio");
        }

        Long costosIdActual = (festival.getCostos() != null) ? festival.getCostos().getId() : null;
        if (!request.costosId().equals(costosIdActual)) {
            Costos nuevoCostos = costosRepository.findById(request.costosId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No se encontró la configuración de costos con id: " + request.costosId()));

            if (festivalRepository.existsByCostos_IdAndIdNot(request.costosId(), id)) {
                throw new IllegalArgumentException(
                        "La configuración de costos con id: " + request.costosId() + " ya está asignada a otro festival");
            }

            festival.setCostos(nuevoCostos);
        }

        festival.setNombre(request.nombre());
        festival.setTemporada(request.temporada());
        festival.setFechaInicio(request.fechaInicio());
        festival.setFechaFin(request.fechaFin());

        Festival actualizado = festivalRepository.save(festival);
        return toFestivalResponseDto(actualizado);
    }

    @Transactional(readOnly = true)
    public List<FestivalResponseDto> buscarFestivales(String nombre, Temporada temporada,
            LocalDate fechaDesde, LocalDate fechaHasta) {

        if (fechaDesde != null && fechaHasta != null && fechaDesde.isAfter(fechaHasta)) {
            throw new IllegalArgumentException("La fecha 'desde' no puede ser posterior a la fecha 'hasta'");
        }

        String nombreFiltro = (nombre != null && !nombre.trim().isEmpty()) ? nombre.trim() : null;

        List<Festival> festivales = festivalRepository.buscarPorCriterios(
                nombreFiltro, temporada, fechaDesde, fechaHasta);

        List<FestivalResponseDto> resultado = new ArrayList<>();
        for (Festival festival : festivales) {
            resultado.add(toFestivalResponseDto(festival));
        }
        return resultado;
    }

    private FestivalResponseDto toFestivalResponseDto(Festival festival) {
        Long costosId = (festival.getCostos() != null) ? festival.getCostos().getId() : null;
        return new FestivalResponseDto(
                festival.getId(),
                festival.getNombre(),
                festival.getTemporada(),
                festival.getFechaInicio(),
                festival.getFechaFin(),
                costosId
        );
    }
}