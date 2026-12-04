package com.zenkai.pe.UniversidadPOO.service;

import com.zenkai.pe.UniversidadPOO.Entity.Alumno;
import com.zenkai.pe.UniversidadPOO.Entity.Aula;
import com.zenkai.pe.UniversidadPOO.Entity.Curso;
import com.zenkai.pe.UniversidadPOO.Entity.Profesor;
import com.zenkai.pe.UniversidadPOO.Entity.Seccion;
import com.zenkai.pe.UniversidadPOO.Entity.Usuario;
import com.zenkai.pe.UniversidadPOO.dto.AlumnoDTO;
import com.zenkai.pe.UniversidadPOO.dto.CrearSeccionDTO;
import com.zenkai.pe.UniversidadPOO.dto.ProfesorDTO;
import com.zenkai.pe.UniversidadPOO.enums.EstadoUsuario;
import com.zenkai.pe.UniversidadPOO.enums.RolUsuario;
import com.zenkai.pe.UniversidadPOO.repository.IAlumnoRepository;
import com.zenkai.pe.UniversidadPOO.repository.IProfesorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import com.zenkai.pe.UniversidadPOO.repository.IUsuarioRepository;
import java.util.function.Consumer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdministradorService {

    @Autowired
    private IAlumnoRepository ialumnoRepository;

    @Autowired
    private IProfesorRepository iprofesorRepository;

    @Autowired
    private IUsuarioRepository iusuarioRepository;

    @Autowired
    private SeccionService seccionService;
    
    /* ALUMNO */
    private static <T> void actualizarSiPresente(T valor, Consumer<T> setter) {
        if (valor != null) {
            setter.accept(valor);
        }
    }

    public Alumno actualizarAlumno(String codigo, AlumnoDTO datos) {
        Alumno alumno = ialumnoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Alumno no encontrado"
                ));

        actualizarSiPresente(datos.getNombres(), alumno::setNombres);
        actualizarSiPresente(datos.getApellidos(), alumno::setApellidos);
        actualizarSiPresente(datos.getDni(), alumno::setDni);
        actualizarSiPresente(datos.getNumero(), alumno::setNumero);
        actualizarSiPresente(datos.getCorreo(), alumno::setCorreo);
        actualizarSiPresente(datos.getEstado(), alumno::setEstado);
        actualizarSiPresente(datos.getCumpleanos(), alumno::setCumpleanos);
        actualizarSiPresente(datos.getSexo(), alumno::setSexo);
        actualizarSiPresente(datos.getCiclo(), alumno::setCiclo);
        actualizarSiPresente(datos.getCampus(), alumno::setCampus);
        actualizarSiPresente(datos.getModalidad(), alumno::setModalidad);
        actualizarSiPresente(datos.getCarrera(), alumno::setCarrera);

        return ialumnoRepository.save(alumno);
    }

    public Alumno crearAlumno(AlumnoDTO datos) {
        if (ialumnoRepository.findByCodigo(datos.getCodigo()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un alumno con ese código"
            );
        }

        Alumno alumno = new Alumno();

        alumno.setCodigo(datos.getCodigo());
        alumno.setNombres(datos.getNombres());
        alumno.setApellidos(datos.getApellidos());
        alumno.setDni(datos.getDni());
        alumno.setNumero(datos.getNumero());
        alumno.setCorreo(datos.getCorreo());
        alumno.setCumpleanos(datos.getCumpleanos());

        if (datos.getSexo() != null) {
            alumno.setSexo(datos.getSexo());
        }

        if (datos.getCiclo() != null) {
            alumno.setCiclo(datos.getCiclo());
        }

        alumno.setCampus(datos.getCampus());
        alumno.setModalidad(datos.getModalidad());
        alumno.setCarrera(datos.getCarrera());

        alumno.setRol(RolUsuario.ESTUDIANTE);
        alumno.setEstado(EstadoUsuario.ACTIVO);

        return ialumnoRepository.save(alumno);
    }

    @PersistenceContext
    private EntityManager entityManager;

    /* SECCION */
    
    @Transactional
    public Seccion actualizarSeccion(Integer id, CrearSeccionDTO datos) {
        Seccion seccion = entityManager.find(Seccion.class, id);

        if (seccion == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Sección no encontrada");
        }

        String numero = datos.numero() == null ? "" : datos.numero().strip();
        if (!numero.matches("[0-9]{5}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El número debe tener cinco dígitos");
        }

        if (seccionService.findByNumero(numero)
                .filter(otra -> otra.getId_seccion() != seccion.getId_seccion())
                .isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ya existe otra sección con ese número");
        }

        if (datos.idCurso() == null || datos.idCurso() <= 0
                || datos.idAula() == null || datos.idAula() <= 0
                || (datos.idProfesor() != null && datos.idProfesor() <= 0)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Indica IDs válidos para curso, aula y profesor");
        }

        Curso curso = entityManager.find(Curso.class, datos.idCurso());
        if (curso == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Curso no encontrado");
        }

        Aula aula = entityManager.find(Aula.class, datos.idAula());
        if (aula == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Aula no encontrada");
        }

        Profesor profesor = null;
        if (datos.idProfesor() != null) {
            profesor = iprofesorRepository.findById(datos.idProfesor())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Profesor no encontrado"));
        }

        seccion.setNumero(numero);
        seccion.setCurso(curso);
        seccion.setAula(aula);
        seccion.setProfesor(profesor);
        seccion.setPeriodo(datos.periodo());
        seccion.setTurno(datos.turno());

        return seccion;
    }
    
    @Transactional
    public Seccion crearSeccion(CrearSeccionDTO datos) {
        String numero = datos.numero() == null ? "" : datos.numero().strip();
        if (!numero.matches("[0-9]{5}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El número de sección debe tener cinco dígitos");
        }
        if (datos.idCurso() == null || datos.idCurso() <= 0
                || datos.idAula() == null || datos.idAula() <= 0
                || (datos.idProfesor() != null && datos.idProfesor() <= 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Indica IDs válidos de curso, aula y profesor si corresponde");
        }
        if (seccionService.findByNumero(numero).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe una sección con ese número");
        }

        Curso curso = entityManager.find(Curso.class, datos.idCurso());
        if (curso == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Curso no encontrado");
        }

        Aula aula = entityManager.find(Aula.class, datos.idAula());
        if (aula == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Aula no encontrada");
        }

        Profesor profesor = null;
        if (datos.idProfesor() != null) {
            profesor = iprofesorRepository.findById(datos.idProfesor())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Profesor no encontrado"));
        }

        Seccion seccion = new Seccion();
        seccion.setNumero(numero);
        seccion.setCurso(curso);
        seccion.setAula(aula);
        seccion.setProfesor(profesor);
        seccion.setTurno(datos.turno());
        seccion.setPeriodo(datos.periodo());

        return seccionService.save(seccion);
    }
    
    /* PROFESOR*/
    public Profesor actualizarProfesor(String codigo, ProfesorDTO datos) {
        Profesor profesor = iprofesorRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Profesor no encontrado"
                ));

        // Atributos heredados de Usuario
        if (datos.getNombres() != null) {
            profesor.setNombres(datos.getNombres());
        }

        if (datos.getApellidos() != null) {
            profesor.setApellidos(datos.getApellidos());
        }

        if (datos.getDni() != null) {
            profesor.setDni(datos.getDni());
        }

        if (datos.getNumero() != null) {
            profesor.setNumero(datos.getNumero());
        }

        if (datos.getCorreo() != null) {
            profesor.setCorreo(datos.getCorreo());
        }

        if (datos.getEstado() != null) {
            profesor.setEstado(datos.getEstado());
        }

        if (datos.getSexo() != null) {
            profesor.setSexo(datos.getSexo());
        }

        if (datos.getCumpleanos() != null) {
            profesor.setCumpleanos(datos.getCumpleanos());
        }

        // Atributos heredados de Empleado
        if (datos.getSueldo() != null) {
            profesor.setSueldo(datos.getSueldo());
        }

        if (datos.getHoras() != null) {
            profesor.setHoras(datos.getHoras());
        }

        if (datos.getBono() != null) {
            profesor.setBono(datos.getBono());
        }

        if (datos.getBonoCursos() != null) {
            profesor.setBonoCursos(datos.getBonoCursos());
        }

        return iprofesorRepository.save(profesor);
    }

    public Profesor crearProfesor(ProfesorDTO datos) {
        if (iprofesorRepository.findByCodigo(datos.getCodigo()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un profesor con ese código"
            );
        }

        Profesor profesor = new Profesor();

        profesor.setCodigo(datos.getCodigo());
        profesor.setNombres(datos.getNombres());
        profesor.setApellidos(datos.getApellidos());
        profesor.setDni(datos.getDni());
        profesor.setNumero(datos.getNumero());
        profesor.setCorreo(datos.getCorreo());
        profesor.setCumpleanos(datos.getCumpleanos());
        profesor.setSexo(datos.getSexo());
        profesor.setRol(RolUsuario.PROFESOR);
        profesor.setEstado(EstadoUsuario.ACTIVO);
        profesor.setSueldo(datos.getSueldo());
        profesor.setBono(datos.getBono());
        profesor.setHoras(datos.getHoras());
        Double bonoCursos = datos.getBonoCursos();
        profesor.setBonoCursos(bonoCursos != null ? bonoCursos : 30.0);

        return iprofesorRepository.save(profesor);
    }

    public void eliminarUsuario(String codigo) {
        Usuario usuario = iusuarioRepository.findByCodigo(codigo);

        if (usuario == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuario no encontrado"
            );
        }

        iusuarioRepository.delete(usuario);
    }
}
