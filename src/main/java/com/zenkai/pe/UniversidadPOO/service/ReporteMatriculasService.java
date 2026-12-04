package com.zenkai.pe.UniversidadPOO.service;

import com.zenkai.pe.UniversidadPOO.Entity.Alumno;
import com.zenkai.pe.UniversidadPOO.Entity.Matricula;
import com.zenkai.pe.UniversidadPOO.Entity.Seccion;
import com.zenkai.pe.UniversidadPOO.enums.EstadoMatricula;
import jakarta.persistence.EntityManager;
import java.io.*;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.SequencedCollection;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReporteMatriculasService {
    private static final int MAX_REGISTROS = 10_000;
    private static final int MAX_BYTES = 1_000_000;
    private final EntityManager em;

    public ReporteMatriculasService(EntityManager em) {
        this.em = em;
    }

    public record Fila(int id, String alumno, String codigo, EstadoMatricula estado, Double nota) {}
    public record Reporte(List<Fila> aprobados, List<Fila> top, Fila destacada,
                          long total, long calificados, Double promedio) {}
    public record Recuperacion(int recuperadas, int omitidas) {}

    private record Registro(int alumno, int seccion, String estado, Double nota, String periodo)
            implements Serializable {
        @Serial private static final long serialVersionUID = 1L;
    }

    private Seccion buscarSeccion(int id) {
        Seccion seccion = em.find(Seccion.class, id);
        if (seccion == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sección no encontrada");
        }
        return seccion;
    }

    private List<Matricula> matriculas(int id) {
        return em.createQuery("""
                SELECT m FROM Matricula m JOIN FETCH m.alumno
                WHERE m.seccion.id_seccion = :id ORDER BY m.id_matricula
                """, Matricula.class).setParameter("id", id).getResultList();
    }

    private static Fila fila(Matricula m) {
        Alumno alumno = m.getAlumno();
        return new Fila(m.getId_matricula(), alumno.getNombres() + " " + alumno.getApellidos(),
                alumno.getCodigo(), m.getEstado(), m.getNota());
    }

    private static Reporte calcular(List<Matricula> matriculas) {
        Predicate<Matricula> aprobado = m -> m.getEstado() == EstadoMatricula.APROBADO;
        List<Fila> aprobados = matriculas.stream().filter(aprobado)
                .map(ReporteMatriculasService::fila).toList();
        List<Fila> top = matriculas.stream().filter(m -> m.getNota() != null)
                .sorted(Comparator.comparing(Matricula::getNota).reversed()
                        .thenComparingInt(Matricula::getId_matricula))
                .limit(5).map(ReporteMatriculasService::fila).toList();
        SequencedCollection<Fila> ranking = top;
        Fila destacada = ranking.isEmpty() ? null : ranking.getFirst();

        long total = matriculas.stream().count();
        List<Double> notas = matriculas.stream().map(Matricula::getNota)
                .filter(Objects::nonNull).toList();
        long calificados = notas.stream().count();
        double suma = notas.stream().mapToDouble(Double::doubleValue).sum();
        return new Reporte(aprobados, top, destacada, total, calificados,
                calificados == 0 ? null : suma / calificados);
    }

    @Transactional(readOnly = true)
    public Reporte reporte(int id) {
        buscarSeccion(id);
        return calcular(matriculas(id));
    }

    @Transactional(readOnly = true)
    public String reporteTxt(int id) {
        Seccion seccion = buscarSeccion(id);
        List<Matricula> lista = matriculas(id);
        Reporte reporte = calcular(lista);
        String detalle = lista.stream().map(ReporteMatriculasService::fila)
                .map(f -> "%s | %s | %s | %s".formatted(f.codigo(), f.alumno(),
                        f.estado(), f.nota() == null ? "Sin nota" : f.nota()))
                .collect(Collectors.joining("\n"));
        return """
                Sección: %s
                Periodo: %s
                Total: %d
                Calificados: %d
                Aprobados: %d
                Promedio: %s

                Código | Alumno | Estado | Nota
                %s
                """.formatted(seccion.getNumero(), seccion.getPeriodo(), reporte.total(),
                reporte.calificados(), reporte.aprobados().size(),
                reporte.promedio() == null ? "Sin notas" : "%.2f".formatted(reporte.promedio()), detalle);
    }

    @Transactional(readOnly = true)
    public byte[] exportar(int id) throws IOException {
        buscarSeccion(id);
        Registro[] registros = matriculas(id).stream()
                .map(m -> new Registro(m.getAlumno().getId_usuario(), id,
                        m.getEstado().name(), m.getNota(), m.getPeriodo()))
                .toArray(Registro[]::new);
        if (registros.length > MAX_REGISTROS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La sección supera el límite del respaldo");
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(registros);
        }
        if (bytes.size() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El respaldo supera el tamaño permitido");
        }
        return bytes.toByteArray();
    }

    private static Registro[] leer(byte[] datos) {
        if (datos.length == 0 || datos.length > MAX_BYTES) {
            throw respaldoInvalido();
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(datos))) {
            in.setObjectInputFilter(info -> {
                if (info.depth() > 5 || info.references() > 100_000
                        || info.arrayLength() > MAX_REGISTROS || info.streamBytes() > MAX_BYTES) {
                    return ObjectInputFilter.Status.REJECTED;
                }
                Class<?> tipo = info.serialClass();
                if (tipo == null) return ObjectInputFilter.Status.UNDECIDED;
                return tipo == Registro[].class || tipo == Registro.class || tipo == String.class
                        || tipo == Double.class || tipo == Number.class
                        ? ObjectInputFilter.Status.ALLOWED : ObjectInputFilter.Status.REJECTED;
            });
            if (in.readObject() instanceof Registro[] registros && in.read() == -1) {
                return registros;
            }
            throw respaldoInvalido();
        } catch (IOException | ClassNotFoundException e) {
            throw respaldoInvalido();
        }
    }

    private static ResponseStatusException respaldoInvalido() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "El archivo no es un respaldo válido de matrículas");
    }

    @Transactional
    public Recuperacion recuperar(int id, byte[] datos) {
        Registro[] registros = leer(datos);
        Seccion seccion = buscarSeccion(id);
        var existentes = new HashSet<Integer>();
        matriculas(id).forEach(m -> existentes.add(m.getAlumno().getId_usuario()));
        int recuperadas = 0;
        int omitidas = 0;

        for (Registro r : registros) {
            if (r == null || r.seccion() != id || r.alumno() <= 0 || r.estado() == null
                    || r.estado().length() > 20 || r.periodo() == null || r.periodo().length() > 255
                    || (r.nota() != null && (!Double.isFinite(r.nota()) || r.nota() < 0 || r.nota() > 20))) {
                throw respaldoInvalido();
            }
            EstadoMatricula estado;
            try {
                estado = EstadoMatricula.valueOf(r.estado());
            } catch (IllegalArgumentException e) {
                throw respaldoInvalido();
            }
            if (!existentes.add(r.alumno())) {
                omitidas++;
                continue;
            }
            Alumno alumno = em.find(Alumno.class, r.alumno());
            if (alumno == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "El respaldo contiene un alumno que ya no existe");
            }
            Matricula m = new Matricula();
            m.setAlumno(alumno);
            m.setSeccion(seccion);
            m.setEstado(estado);
            m.setNota(r.nota());
            m.setPeriodo(r.periodo());
            em.persist(m);
            recuperadas++;
        }
        return new Recuperacion(recuperadas, omitidas);
    }
}

