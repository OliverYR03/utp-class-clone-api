package com.zenkai.pe.UniversidadPOO.rest;

import com.zenkai.pe.UniversidadPOO.service.ReporteMatriculasService;
import com.zenkai.pe.UniversidadPOO.service.ReporteMatriculasService.Reporte;
import com.zenkai.pe.UniversidadPOO.service.ReporteMatriculasService.Recuperacion;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/admin/secciones/{id}/matriculas")
@PreAuthorize("hasRole('ADMIN')")
public class ReporteMatriculasREST {
    private final ReporteMatriculasService servicio;

    public ReporteMatriculasREST(ReporteMatriculasService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/reporte")
    public Reporte reporte(@PathVariable("id") int id) {
        return servicio.reporte(id);
    }

    @GetMapping("/reporte.txt")
    public ResponseEntity<byte[]> txt(@PathVariable("id") int id) {
        return archivo("matriculas-" + id + ".txt",
                new MediaType("text", "plain", StandardCharsets.UTF_8),
                servicio.reporteTxt(id).getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping("/respaldo")
    public ResponseEntity<byte[]> respaldo(@PathVariable("id") int id) throws IOException {
        return archivo("matriculas-" + id + ".ser", MediaType.APPLICATION_OCTET_STREAM,
                servicio.exportar(id));
    }

    @PostMapping(value = "/respaldo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Recuperacion recuperar(@PathVariable("id") int id,
                                 @RequestParam("archivo") MultipartFile archivo) throws IOException {
        return servicio.recuperar(id, archivo.getBytes());
    }

    private static ResponseEntity<byte[]> archivo(String nombre, MediaType tipo, byte[] datos) {
        return ResponseEntity.ok().contentType(tipo)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + nombre)
                .body(datos);
    }
}

