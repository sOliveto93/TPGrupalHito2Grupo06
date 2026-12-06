package com.unla.hito2.repository;

import com.unla.hito2.Enum.Temporada;
import com.unla.hito2.entity.Costos;
import com.unla.hito2.entity.Festival;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FestivalRepository extends JpaRepository<Festival, Long> {

        // festiva activo o inactivo entre fechas
        @Query("""
                SELECT f
                FROM Festival f
                WHERE (:fechaInicio IS NULL OR f.fechaFin >= :fechaInicio)
                AND (:fechaFin IS NULL OR f.fechaInicio <= :fechaFin)
                ORDER BY f.fechaInicio ASC
                """)
        List<Festival> buscarEntreFechas(@Param("fechaInicio") LocalDate fechaInicio,
                        @Param("fechaFin") LocalDate fechaFin);

        // actuales activos y proximos
        List<Festival> findByFechaFinGreaterThanEqualOrderByFechaInicioAsc(LocalDate fecha);

        @Query("""
               SELECT f FROM Festival f
               WHERE (:nombre IS NULL OR LOWER(f.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
               AND (:temporada IS NULL OR LOWER(f.temporada) LIKE LOWER(CONCAT('%', :temporada, '%')))
               AND (:fechaInicio IS NULL OR f.fechaFin >= :fechaInicio)
               AND (:fechaFin IS NULL OR f.fechaInicio <= :fechaFin)
               ORDER BY f.fechaInicio ASC
               """)
        List<Festival> filtrarFestivales(@Param("nombre") String nombre, @Param("temporada") String temporada,
                        @Param("fechaInicio") LocalDate fechaInicio, @Param("fechaFin") LocalDate fechaFin);

        @Query("SELECT f.costos FROM Festival f WHERE f.id = :idFestival")
        Costos findCostosByFestivalId(@Param("idFestival") Long idFestival);

        boolean existsByCostos_IdAndIdNot(Long costosId, Long id);

        // Búsqueda multicriterio para API REST (temporada exacta, filtros opcionales)
        @Query("""
                        SELECT DISTINCT f
                        FROM Festival f
                        LEFT JOIN FETCH f.costos
                        WHERE (:nombre IS NULL OR LOWER(f.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
                        AND (:temporada IS NULL OR f.temporada = :temporada)
                        AND (:fechaDesde IS NULL OR f.fechaFin >= :fechaDesde)
                        AND (:fechaHasta IS NULL OR f.fechaInicio <= :fechaHasta)
                        ORDER BY f.fechaInicio ASC
                        """)
        List<Festival> buscarPorCriterios(@Param("nombre") String nombre,
                        @Param("temporada") Temporada temporada,
                        @Param("fechaDesde") LocalDate fechaDesde,
                        @Param("fechaHasta") LocalDate fechaHasta);

}