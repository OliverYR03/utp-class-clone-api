package com.zenkai.pe.UniversidadPOO.dto;

public record CrearSeccionDTO(
        String numero,
        Integer idCurso,
        Integer idAula,
        Integer idProfesor,
        String periodo,
        String turno
) {}
