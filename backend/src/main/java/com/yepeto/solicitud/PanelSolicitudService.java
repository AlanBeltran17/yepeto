package com.yepeto.solicitud;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.yepeto.cotizacion.Cotizacion;
import com.yepeto.cotizacion.CotizacionRepository;
import com.yepeto.cotizacion.EstadoCotizacion;
import com.yepeto.fabricacion.Fabricacion;
import com.yepeto.fabricacion.FabricacionRepository;
import com.yepeto.pedido.Pedido;
import com.yepeto.pedido.PedidoRepository;
import com.yepeto.solicitud.dto.PanelDtos.*;
import com.yepeto.solicitud.dto.PanelDtos.Cambio;
import com.yepeto.solicitud.dto.PanelDtos.CotizacionDto;
import com.yepeto.solicitud.dto.PanelDtos.CotizacionRequest;
import com.yepeto.solicitud.dto.PanelDtos.Detalle;
import com.yepeto.solicitud.dto.PanelDtos.EstadoRequest;
import com.yepeto.solicitud.dto.PanelDtos.Resumen;
import com.yepeto.trabajador.Trabajador;
import com.yepeto.trabajador.TrabajadorRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PanelSolicitudService {

    private static final Set<EstadoTrabajo> ESTADOS_PANEL = EnumSet.of(
            EstadoTrabajo.EN_REVISION, EstadoTrabajo.ACEPTADA, EstadoTrabajo.RECHAZADA,
            EstadoTrabajo.CANCELADA, EstadoTrabajo.ENTREGADA);

    private final SolicitudRepository solicitudRepository;
    private final HistorialEstadoRepository historialRepository;
    private final CotizacionRepository cotizacionRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final PedidoRepository pedidoRepository;
    private final FabricacionRepository fabricacionRepository;
    private final SolicitudEstadoService estadoService;

    @Transactional(readOnly = true)
    public List<Resumen> listar(EstadoTrabajo estado, String q) {
        String filtro = (q == null) ? "" : q.trim().toLowerCase();
        return solicitudRepository.findAllConDetalle().stream()
                .filter(s -> estado == null || s.getEstado() == estado)
                .filter(s -> filtro.isEmpty()
                        || s.getCliente().getNombre().toLowerCase().contains(filtro)
                        || s.getCliente().getTelefono().contains(filtro)
                        || s.getCodigo().toLowerCase().contains(filtro))
                .map(s -> new Resumen(s.getId(), s.getCodigo(),
                        s.getCliente().getNombre(), s.getCliente().getTelefono(),
                        nombreMueble(s), s.getFechaRegistro(), s.getEstado()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Detalle detalle(Long id) {
        return toDetalle(buscar(id));
    }

    @Transactional
    public Detalle cotizar(Long id, CotizacionRequest req, String username) {
        Solicitud s = buscar(id);
        if (EnumSet.of(EstadoTrabajo.ACEPTADA, EstadoTrabajo.EN_FABRICACION, EstadoTrabajo.TERMINADA,
                EstadoTrabajo.EN_INSTALACION, EstadoTrabajo.ENTREGADA,
                EstadoTrabajo.CANCELADA).contains(s.getEstado())) {
            throw error("Esta solicitud ya no admite cotizaciones");
        }
        Trabajador t = trabajador(username);

        Cotizacion c = new Cotizacion();
        c.setSolicitud(s);
        c.setTrabajador(t);
        c.setMonto(req.monto());
        c.setMaterialesDefinidos(req.materialesDefinidos());
        c.setFechaEstimadaEntrega(req.fechaEstimadaEntrega());
        cotizacionRepository.save(c);

        estadoService.cambiar(s, EstadoTrabajo.COTIZADA,
                "Cotización registrada: " + req.monto() + " Bs", t);
        return toDetalle(s);
    }

    @Transactional
    public Detalle cambiarEstado(Long id, EstadoRequest req, String username) {
        Solicitud s = buscar(id);
        EstadoTrabajo nuevo = req.estado();

        if (!ESTADOS_PANEL.contains(nuevo)) {
            throw error("Ese estado lo actualiza fabricación o instalación");
        }
        if (s.getEstado() == nuevo) {
            throw error("La solicitud ya está en ese estado");
        }
        if (EnumSet.of(EstadoTrabajo.EN_FABRICACION, EstadoTrabajo.EN_INSTALACION,
                EstadoTrabajo.ENTREGADA, EstadoTrabajo.CANCELADA).contains(s.getEstado())) {
            throw error("No se puede cambiar el estado en esta etapa");
        }

        Pedido pedido = pedidoRepository.findBySolicitudId(id).orElse(null);
        List<Cotizacion> cotizaciones = cotizacionRepository.findBySolicitudIdOrderByFechaDesc(id);
        Trabajador t = trabajador(username);

        if (nuevo == EstadoTrabajo.ENTREGADA) {
            if (s.getEstado() != EstadoTrabajo.TERMINADA) {
                throw error("Solo se puede entregar un mueble terminado");
            }
            if (pedido != null && pedido.isRequiereInstalacion()) {
                throw error("Este pedido incluye instalación: la entrega la confirma el personal de instalación");
            }
        }

        if (nuevo == EstadoTrabajo.ACEPTADA) {
            if (pedido != null) {
                throw error("Esta solicitud ya tiene un pedido");
            }
            Cotizacion pendiente = cotizaciones.stream()
                    .filter(c -> c.getEstado() == EstadoCotizacion.ENVIADA)
                    .findFirst()
                    .orElseThrow(() -> error("Registra una cotización antes de aceptar"));
            pendiente.setEstado(EstadoCotizacion.ACEPTADA);
            pendiente.setFechaRespuesta(LocalDateTime.now());

            Pedido p = new Pedido();
            p.setCotizacion(pendiente);
            p.setFechaLimite(pendiente.getFechaEstimadaEntrega());
            p.setRequiereInstalacion(Boolean.TRUE.equals(req.requiereInstalacion()));
            pedidoRepository.save(p);

            Fabricacion f = new Fabricacion();
            f.setPedido(p);
            fabricacionRepository.save(f);
        }

        if (nuevo == EstadoTrabajo.RECHAZADA) {
            cotizaciones.stream()
                    .filter(c -> c.getEstado() == EstadoCotizacion.ENVIADA)
                    .findFirst()
                    .ifPresent(c -> {
                        c.setEstado(EstadoCotizacion.RECHAZADA);
                        c.setFechaRespuesta(LocalDateTime.now());
                    });
        }

        estadoService.cambiar(s, nuevo, req.observacion(), t);
        return toDetalle(s);
    }

    // ---------- auxiliares ----------
    private ResponseStatusException error(String msg) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
    }

    private Solicitud buscar(Long id) {
        return solicitudRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud no encontrada"));
    }

    private Trabajador trabajador(String username) {
        return trabajadorRepository.findByUsername(username).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no válido"));
    }

    private String nombreMueble(Solicitud s) {
        return s.getProducto() != null ? s.getProducto().getNombre() : "Mueble a medida";
    }

    private Detalle toDetalle(Solicitud s) {
        var cotizaciones = cotizacionRepository.findBySolicitudIdOrderByFechaDesc(s.getId()).stream()
                .map(c -> new CotizacionDto(c.getId(), c.getFecha(), c.getMonto(),
                        c.getMaterialesDefinidos(), c.getFechaEstimadaEntrega(),
                        c.getEstado(), c.getTrabajador().getNombre()))
                .toList();
        var historial = historialRepository.findBySolicitudIdOrderByFechaAsc(s.getId()).stream()
                .map(h -> new Cambio(h.getFecha(), h.getEstadoNuevo(), h.getObservacion(),
                        h.getTrabajador() != null ? h.getTrabajador().getNombre() : "Cliente / sistema"))
                .toList();
        var c = s.getCliente();
        return new Detalle(s.getId(), s.getCodigo(), s.getEstado(), s.getTipo().name(),
                s.getFechaRegistro(), c.getNombre(), c.getTelefono(), c.getCorreo(), c.getDireccion(),
                nombreMueble(s), s.getMedidasAproximadas(), s.getColor(), s.getDistribucion(),
                s.getCantidadCompartimentos(), s.getTipoPuertas(), s.getAccesorios(),
                s.getAcabado(), s.getObservaciones(), cotizaciones, historial);
    }
}