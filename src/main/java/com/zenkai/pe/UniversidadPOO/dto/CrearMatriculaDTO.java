package com.zenkai.pe.UniversidadPOO.dto;

import com.zenkai.pe.UniversidadPOO.enums.EstadoMatricula;

/**
 *
 * @author Oliver Cavsa
 */
public record CrearMatriculaDTO(
        Integer idAlumno,
        Integer idSeccion,
        EstadoMatricula estado,
        Double nota,
        String periodo
) {}