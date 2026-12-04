package com.zenkai.pe.UniversidadPOO.rest;

import com.zenkai.pe.UniversidadPOO.Entity.Alumno;
import com.zenkai.pe.UniversidadPOO.Entity.Matricula;
import com.zenkai.pe.UniversidadPOO.Entity.Profesor;
import com.zenkai.pe.UniversidadPOO.Entity.Seccion;
import com.zenkai.pe.UniversidadPOO.Utils.Paginador;
import com.zenkai.pe.UniversidadPOO.dto.AlumnoDTO;
import com.zenkai.pe.UniversidadPOO.dto.CrearMatriculaDTO;
import com.zenkai.pe.UniversidadPOO.dto.CrearSeccionDTO;
import com.zenkai.pe.UniversidadPOO.dto.EditarMatriculaDTO;
import com.zenkai.pe.UniversidadPOO.dto.ProfesorDTO;
import com.zenkai.pe.UniversidadPOO.dto.UsuarioDTO;
import com.zenkai.pe.UniversidadPOO.enums.EstadoMatricula;
import com.zenkai.pe.UniversidadPOO.repository.ISeccionRepository;
import com.zenkai.pe.UniversidadPOO.service.AdministradorService;
import com.zenkai.pe.UniversidadPOO.service.AlumnoService;
import com.zenkai.pe.UniversidadPOO.service.MatriculaService;
import com.zenkai.pe.UniversidadPOO.service.ProfesorService;
import com.zenkai.pe.UniversidadPOO.service.SeccionService;
import com.zenkai.pe.UniversidadPOO.service.UsuarioMapper;
import com.zenkai.pe.UniversidadPOO.service.UsuarioService;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/admin")
public class AdministradorREST {

    /* AUTO INYECCIÓN */
    @Autowired
    private AdministradorService administradorService;

    @Autowired
    private ProfesorService profesorService;

    @Autowired
    private AlumnoService alumnoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioMapper usuarioMapper;

    @Autowired
    private MatriculaService matriculaService;

     @Autowired
    private SeccionService seccionService;

    /* USUARIOS */
    @GetMapping("/usuarios/{codigo}/info")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioDTO listarProfesor(@PathVariable("codigo") String codigo) {
        return usuarioService.findUsuarioByCodigo(codigo)
                .map(usuarioMapper::convertirADTO)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));

    }

    @DeleteMapping("/usuarios/{codigo}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarUsuario(
            @PathVariable("codigo") String codigo) {

        administradorService.eliminarUsuario(codigo);
    }

    /*   PROFESORES CRUD   */
    @GetMapping("/usuarios/profesores")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> listarProfesores(@RequestParam(defaultValue = "1") int pagina, @RequestParam(defaultValue = "20") int filas, @RequestParam(defaultValue = "apellidos") String ordenarPor, @RequestParam(defaultValue = "true") boolean ascendente, @RequestParam(defaultValue = "") String texto) {
        Paginador<ProfesorDTO> paginador = new Paginador<>();

        paginador.establecerDatos(profesorService.ordenarProfesores(ordenarPor, ascendente, texto));
        paginador.establecerFilasPorPagina(filas);
        if (pagina < 1 || pagina > paginador.getTotalPaginas()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Pagina fuera de rango");
        }

        paginador.irAPagina(pagina);
        return Map.of("profesores", paginador.obtenerPagina(), "paginaActual", paginador.getPaginaActual(), "totalPaginas", paginador.getTotalPaginas(), "totalRegistros", paginador.getTotalRegistros());

    }

    @PutMapping("/usuarios/profesores/{codigo}/update")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioDTO actualizarProfesor(
            @PathVariable("codigo") String codigo,
            @RequestBody ProfesorDTO datos) {

        Profesor profesor = administradorService.actualizarProfesor(codigo, datos);
        return usuarioMapper.convertirADTO(profesor);
    }

    @PostMapping("/usuarios/profesores/nuevo")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioDTO crearProfesor(@RequestBody ProfesorDTO datos) {
        Profesor profesor = administradorService.crearProfesor(datos);
        return usuarioMapper.convertirADTO(profesor);
    }

    /* ALUMNOS CRUD*/
    @GetMapping("/usuarios/alumnos")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> listarAlumnos(@RequestParam(defaultValue = "1") int pagina, @RequestParam(defaultValue = "5") int filas, @RequestParam(defaultValue = "apellidos") String ordenarPor, @RequestParam(defaultValue = "true") boolean ascendente, @RequestParam(defaultValue = "") String texto) {
        Paginador<UsuarioDTO> paginador = new Paginador<>();

        paginador.establecerDatos(
                alumnoService.ordenarAlumnos(ordenarPor, ascendente, texto));
        paginador.establecerFilasPorPagina(filas);
        if (pagina < 1 || pagina > paginador.getTotalPaginas()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Página fuera de rango");
        }

        paginador.irAPagina(pagina);
        return Map.of("alumnos", paginador.obtenerPagina(), "paginaActual", paginador.getPaginaActual(), "totalPaginas", paginador.getTotalPaginas(), "totalRegistros", paginador.getTotalRegistros());

    }

    @PutMapping("/usuarios/alumnos/{codigo}/update")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioDTO actualizarAlumno(
            @PathVariable("codigo") String codigo,
            @RequestBody AlumnoDTO datos) {

        Alumno alumno = administradorService.actualizarAlumno(codigo, datos);
        return usuarioMapper.convertirADTO(alumno);
    }

    @PostMapping("/usuarios/alumnos/nuevo")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioDTO crearAlumno(@RequestBody AlumnoDTO datos) {
        Alumno alumno = administradorService.crearAlumno(datos);
        return usuarioMapper.convertirADTO(alumno);
    }

    /* MATRICULAS */
    @GetMapping("/matriculas/")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> listarMatriculas(@RequestParam(defaultValue = "1") int pagina, @RequestParam(defaultValue = "20") int filas,
        @RequestParam(required = false) EstadoMatricula estado, @RequestParam(required = false) Integer idSeccion
        ) {
            Paginador<Matricula> paginador = new Paginador<>();
            paginador.establecerDatos(matriculaService.listarMatriculas(estado, idSeccion));
            paginador.establecerFilasPorPagina(filas);
            if (pagina < 1 || pagina > paginador.getTotalPaginas()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Pagina fuera de rango");
            }

            paginador.irAPagina(pagina);

            return Map.of("matriculas", paginador.obtenerPagina(), "paginaActual", paginador.getPaginaActual(), "totalPaginas", paginador.getTotalPaginas(), "totalRegistros", paginador.getTotalRegistros());
        }

        @PostMapping("/matriculas/nuevo")
        public ResponseEntity<Matricula> saveMatricula(
                @RequestBody CrearMatriculaDTO datos
        ) {
            Matricula guardada = matriculaService.crear(datos);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(guardada);
        }

        @PutMapping("/matriculas/{id}/update")
    @PreAuthorize("hasRole('ADMIN')")
    public Matricula actualizarMatricula(
            @PathVariable("id") Integer id,
            @RequestBody EditarMatriculaDTO datos
    ) {
        return matriculaService.actualizarMatricula(id, datos);
    }
    @PatchMapping("/matriculas/{id}/retirar")
    @PreAuthorize("hasRole('ADMIN')")
    public Matricula retirarMatricula(@PathVariable("id") Integer id) {
        return matriculaService.retirarMatricula(id);
    }

    /* SECCIONES */
        @GetMapping("/secciones/")
        @PreAuthorize("hasRole('ADMIN')")
        public Map<String, Object> listarSecciones(
                @RequestParam(defaultValue = "1") int pagina,
                @RequestParam(defaultValue = "20") int filas,
                @RequestParam(required = false) String periodo
        ) {
            if (filas <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Las filas deben ser mayores que cero");
            }

            Paginador<Seccion> paginador = new Paginador<>();
            paginador.establecerDatos(seccionService.listarSecciones(periodo));
            paginador.establecerFilasPorPagina(filas);

            if (pagina < 1 || pagina > paginador.getTotalPaginas()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Página fuera de rango");
            }

            paginador.irAPagina(pagina);

            return Map.of(
                    "secciones", paginador.obtenerPagina(),
                    "paginaActual", paginador.getPaginaActual(),
                    "totalPaginas", paginador.getTotalPaginas(),
                    "totalRegistros", paginador.getTotalRegistros()
            );
        }

        @PostMapping("/secciones/nuevo")
        @PreAuthorize("hasRole('ADMIN')")
        @ResponseStatus(HttpStatus.CREATED)
        public Seccion crearSeccion(@RequestBody CrearSeccionDTO datos) {
            return administradorService.crearSeccion(datos);
        }

        @PutMapping("/secciones/{id}/update")
        @PreAuthorize("hasRole('ADMIN')")
        public Seccion actualizarSeccion(
                @PathVariable("id") Integer id,
                @RequestBody CrearSeccionDTO datos
        ) {
            return administradorService.actualizarSeccion(id, datos);
        }
}
