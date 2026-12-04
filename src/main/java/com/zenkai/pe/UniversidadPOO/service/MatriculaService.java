package com.zenkai.pe.UniversidadPOO.service;

import com.zenkai.pe.UniversidadPOO.Entity.Alumno;
import com.zenkai.pe.UniversidadPOO.Entity.Matricula;
import com.zenkai.pe.UniversidadPOO.Entity.Seccion;
import com.zenkai.pe.UniversidadPOO.Utils.Comparador;
import com.zenkai.pe.UniversidadPOO.dto.CrearMatriculaDTO;
import com.zenkai.pe.UniversidadPOO.dto.EditarMatriculaDTO;
import com.zenkai.pe.UniversidadPOO.enums.EstadoMatricula;
import com.zenkai.pe.UniversidadPOO.repository.IMatriculaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MatriculaService implements IMatriculaRepository {

    @Autowired
    private IMatriculaRepository imatriculaRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Matricula> findMatriculas(int idAlumno, EstadoMatricula estado, Sort sort) {
        return imatriculaRepository.findMatriculas(
                idAlumno,
                EstadoMatricula.EN_CURSO,
                sort
        );
    }

    public List<Matricula> listarMatriculas(EstadoMatricula estado, Integer idSeccion) {

        Comparator<Matricula> porEstado = new Comparador<>(
                Matricula::getEstado,
                Comparator.naturalOrder(),
                true
        );
        

        return findAll().stream()
                .filter(matricula -> idSeccion == null
                        || matricula.getSeccion().getId_seccion() == idSeccion)
                .filter(matricula -> estado == null || matricula.getEstado() == estado)
                .sorted(porEstado.thenComparingInt(Matricula::getId_matricula))
                .toList();
    }

    
    @Override
    public List<Matricula> findAll() {
        return imatriculaRepository.findAll();
    }

    @Transactional
    public Matricula crear(CrearMatriculaDTO datos) {
        if (datos.idAlumno() == null || datos.idSeccion() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El alumno y la sección son obligatorios");
        }

        Alumno alumno = entityManager.find(Alumno.class, datos.idAlumno());
        Seccion seccion = entityManager.find(Seccion.class, datos.idSeccion());

        if (alumno == null || seccion == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "El alumno o la sección no existe");
        }
        if (imatriculaRepository.contarPorAlumnoYSeccion(
            datos.idAlumno(), datos.idSeccion()) > 0) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El alumno ya está matriculado en esta sección."
        );
    }

        Matricula matricula = new Matricula();
        matricula.setAlumno(alumno);
        matricula.setSeccion(seccion);
        matricula.setEstado(datos.estado());
        matricula.setNota(datos.nota());
        matricula.setPeriodo(seccion.getPeriodo());

        return save(matricula);
    }

    @Override
    public <S extends Matricula> S save(S entity) {
        return imatriculaRepository.save(entity);
    }

    @Transactional
    public Matricula actualizarMatricula(Integer id, EditarMatriculaDTO datos) {
        Matricula matricula = imatriculaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Matrícula no encontrada"));

        if (datos.estado() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El estado es obligatorio");
        }

        Double nota = datos.nota();
        if (nota != null && (!Double.isFinite(nota) || nota < 0 || nota > 20)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La nota debe estar entre 0 y 20");
        }

        matricula.setNota(nota);
        matricula.setEstado(datos.estado());

        return matricula;
    }
    
    @Transactional
    public Matricula retirarMatricula(Integer id) {
        Matricula matricula = imatriculaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Matrícula no encontrada"));

        matricula.setEstado(EstadoMatricula.RETIRADO);
        return matricula;
    }
    
    @Override
    public void flush() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public <S extends Matricula> S saveAndFlush(S entity) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public <S extends Matricula> List<S> saveAllAndFlush(Iterable<S> entities) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void deleteAllInBatch(Iterable<Matricula> entities) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void deleteAllInBatch() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public <S extends Matricula> List<S> findAll(Example<S> example, Sort sort) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public <S extends Matricula> List<S> saveAll(Iterable<S> entities) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public long count() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void delete(Matricula entity) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void deleteAll(Iterable<? extends Matricula> entities) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void deleteAll() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public List<Matricula> findAll(Sort sort) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public Page<Matricula> findAll(Pageable pageable) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public <S extends Matricula> Optional<S> findOne(Example<S> example) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public <S extends Matricula> Page<S> findAll(Example<S> example, Pageable pageable) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public <S extends Matricula> long count(Example<S> example) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public <S extends Matricula> boolean exists(Example<S> example) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public <S extends Matricula, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void deleteAllByIdInBatch(Iterable<Integer> ids) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public Matricula getOne(Integer id) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public Matricula getById(Integer id) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public Matricula getReferenceById(Integer id) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public <S extends Matricula> List<S> findAll(Example<S> example) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public List<Matricula> findAllById(Iterable<Integer> ids) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public Optional<Matricula> findById(Integer id) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public boolean existsById(Integer id) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void deleteById(Integer id) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void deleteAllById(Iterable<? extends Integer> ids) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public long contarPorAlumnoYSeccion(Integer idAlumno, Integer idSeccion) {
        return imatriculaRepository.contarPorAlumnoYSeccion(idAlumno, idSeccion);
    }

}
