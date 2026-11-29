package com.sistemareclamos.api.reportes;

import com.sistemareclamos.api.reportes.DatosReporte.Col;
import com.sistemareclamos.api.reportes.DatosReporte.Tipo;
import com.sistemareclamos.api.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReporteEntidadesService {

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ReclamoRepository reclamoRepo;
    private final CiudadanoRepository ciudadanoRepo;
    private final UsuarioRepository usuarioRepo;
    private final AreaRepository areaRepo;
    private final CategoriaRepository categoriaRepo;
    private final RolRepository rolRepo;
    private final SeguimientoRepository seguimientoRepo;
    private final NotificacionRepository notificacionRepo;
    private final DocumentoRepository documentoRepo;

    public DatosReporte reclamos() {
        List<Object[]> filas = reclamoRepo.findAll().stream().map(r -> new Object[]{
                r.getIdReclamo(),
                texto(r.getAsunto()),
                r.getEstado(),
                r.getPrioridad(),
                r.getArea() != null ? r.getArea().getNombre() : "Sin área",
                fecha(r.getFechaRegistro())
        }).toList();

        return new DatosReporte("reclamos", "Listado de reclamos", "Todos los registros",
                List.of(new Col("ID", 35, Tipo.ENTERO),
                        new Col("Asunto", 150, Tipo.TEXTO),
                        new Col("Estado", 75, Tipo.TEXTO),
                        new Col("Prioridad", 65, Tipo.TEXTO),
                        new Col("Área", 105, Tipo.TEXTO),
                        new Col("Fecha", 85, Tipo.TEXTO)),
                filas, "Total de reclamos", filas.size(), List.of(), List.of(), "Reclamos");
    }

    public DatosReporte ciudadanos() {
        List<Object[]> filas = ciudadanoRepo.findAll().stream().map(c -> new Object[]{
                c.getIdCiudadano(),
                c.getDni(),
                c.getNombres() + " " + c.getApellidos(),
                texto(c.getCorreo()),
                texto(c.getTelefono())
        }).toList();

        return new DatosReporte("ciudadanos", "Listado de ciudadanos", "Todos los registros",
                List.of(new Col("ID", 35, Tipo.ENTERO),
                        new Col("DNI", 65, Tipo.TEXTO),
                        new Col("Nombres y apellidos", 165, Tipo.TEXTO),
                        new Col("Correo", 170, Tipo.TEXTO),
                        new Col("Teléfono", 80, Tipo.TEXTO)),
                filas, "Total de ciudadanos", filas.size(), List.of(), List.of(), "Ciudadanos");
    }

    public DatosReporte usuarios() {
        List<Object[]> filas = usuarioRepo.findAll().stream().map(u -> new Object[]{
                u.getIdUsuario(),
                u.getNombreUsuario(),
                u.getNombres(),
                u.getRol() != null ? u.getRol().getNombre() : "—",
                u.getArea() != null ? u.getArea().getNombre() : "—",
                Boolean.TRUE.equals(u.getEstado()) ? "Activo" : "Inactivo"
        }).toList();

        return new DatosReporte("usuarios", "Listado de usuarios", "Todos los registros",
                List.of(new Col("ID", 35, Tipo.ENTERO),
                        new Col("Usuario", 90, Tipo.TEXTO),
                        new Col("Nombres", 130, Tipo.TEXTO),
                        new Col("Rol", 85, Tipo.TEXTO),
                        new Col("Área", 115, Tipo.TEXTO),
                        new Col("Estado", 60, Tipo.TEXTO)),
                filas, "Total de usuarios", filas.size(), List.of(), List.of(), "Usuarios");
    }

    public DatosReporte areas() {
        List<Object[]> filas = areaRepo.findAll().stream().map(a -> new Object[]{
                a.getIdArea(),
                a.getNombre(),
                texto(a.getDescripcion())
        }).toList();

        return new DatosReporte("areas", "Listado de áreas", "Todos los registros",
                List.of(new Col("ID", 45, Tipo.ENTERO),
                        new Col("Nombre", 170, Tipo.TEXTO),
                        new Col("Descripción", 300, Tipo.TEXTO)),
                filas, "Total de áreas", filas.size(), List.of(), List.of(), "Áreas");
    }

    public DatosReporte categorias() {
        List<Object[]> filas = categoriaRepo.findAll().stream().map(c -> new Object[]{
                c.getIdCategoria(),
                c.getNombre(),
                c.getPlazoDias() != null ? c.getPlazoDias() : 15,
                texto(c.getDescripcion())
        }).toList();

        return new DatosReporte("categorias", "Listado de categorías", "Todos los registros",
                List.of(new Col("ID", 40, Tipo.ENTERO),
                        new Col("Nombre", 140, Tipo.TEXTO),
                        new Col("Plazo (días)", 75, Tipo.ENTERO),
                        new Col("Descripción", 260, Tipo.TEXTO)),
                filas, "Total de categorías", filas.size(), List.of(), List.of(), "Categorías");
    }

    public DatosReporte roles() {
        List<Object[]> filas = rolRepo.findAll().stream().map(r -> new Object[]{
                r.getIdRol(),
                r.getNombre(),
                texto(r.getDescripcion())
        }).toList();

        return new DatosReporte("roles", "Listado de roles", "Todos los registros",
                List.of(new Col("ID", 45, Tipo.ENTERO),
                        new Col("Nombre", 150, Tipo.TEXTO),
                        new Col("Descripción", 320, Tipo.TEXTO)),
                filas, "Total de roles", filas.size(), List.of(), List.of(), "Roles");
    }

    public DatosReporte seguimientos() {
        List<Object[]> filas = seguimientoRepo.findAll().stream().map(s -> new Object[]{
                s.getIdSeguimiento(),
                s.getReclamo() != null ? s.getReclamo().getIdReclamo() : 0L,
                s.getEstado(),
                texto(s.getAccionRealizada()),
                s.getUsuario() != null ? s.getUsuario().getNombres() : "—",
                fecha(s.getFechaHora())
        }).toList();

        return new DatosReporte("seguimientos", "Listado de seguimientos", "Todos los registros",
                List.of(new Col("ID", 35, Tipo.ENTERO),
                        new Col("Reclamo", 55, Tipo.ENTERO),
                        new Col("Estado", 75, Tipo.TEXTO),
                        new Col("Acción realizada", 160, Tipo.TEXTO),
                        new Col("Responsable", 105, Tipo.TEXTO),
                        new Col("Fecha", 85, Tipo.TEXTO)),
                filas, "Total de seguimientos", filas.size(), List.of(), List.of(), "Seguimientos");
    }

    public DatosReporte notificaciones() {
        List<Object[]> filas = notificacionRepo.findAll().stream().map(n -> new Object[]{
                n.getIdNotificacion(),
                n.getReclamo() != null ? n.getReclamo().getIdReclamo() : 0L,
                texto(n.getAsunto()),
                n.getEstado(),
                Boolean.TRUE.equals(n.getLeida()) ? "Sí" : "No",
                fecha(n.getFechaEnvio())
        }).toList();

        return new DatosReporte("notificaciones", "Listado de notificaciones", "Todos los registros",
                List.of(new Col("ID", 35, Tipo.ENTERO),
                        new Col("Reclamo", 55, Tipo.ENTERO),
                        new Col("Asunto", 215, Tipo.TEXTO),
                        new Col("Estado", 70, Tipo.TEXTO),
                        new Col("Leída", 50, Tipo.TEXTO),
                        new Col("Fecha envío", 90, Tipo.TEXTO)),
                filas, "Total de notificaciones", filas.size(), List.of(), List.of(), "Notificaciones");
    }

    public DatosReporte documentos() {
        List<Object[]> filas = documentoRepo.findAll().stream().map(d -> new Object[]{
                d.getIdDocumento(),
                d.getReclamo() != null ? d.getReclamo().getIdReclamo() : 0L,
                texto(d.getNombreArchivo()),
                texto(d.getOrigen()),
                d.getTamanio() != null ? d.getTamanio() / 1024 : 0L,
                fecha(d.getFechaCarga())
        }).toList();

        return new DatosReporte("documentos", "Listado de documentos", "Todos los registros",
                List.of(new Col("ID", 35, Tipo.ENTERO),
                        new Col("Reclamo", 55, Tipo.ENTERO),
                        new Col("Archivo", 200, Tipo.TEXTO),
                        new Col("Origen", 80, Tipo.TEXTO),
                        new Col("KB", 55, Tipo.ENTERO),
                        new Col("Fecha carga", 90, Tipo.TEXTO)),
                filas, "Total de documentos", filas.size(), List.of(), List.of(), "Documentos");
    }

    private String texto(String s) {
        return s == null ? "—" : s;
    }

    private String fecha(LocalDateTime f) {
        return f == null ? "—" : f.format(FECHA_HORA);
    }
}