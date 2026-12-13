package com.yepeto.instalacion;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.yepeto.instalacion.InstalacionDtos.*;
import com.yepeto.instalacion.InstalacionDtos.ConfirmarRequest;
import com.yepeto.instalacion.InstalacionDtos.Ficha;
import com.yepeto.instalacion.InstalacionDtos.ProgramarRequest;
import com.yepeto.instalacion.InstalacionDtos.Resumen;
import com.yepeto.pedido.Pedido;
import com.yepeto.pedido.PedidoRepository;
import com.yepeto.solicitud.EstadoTrabajo;
import com.yepeto.solicitud.Solicitud;
import com.yepeto.solicitud.SolicitudEstadoService;
import com.yepeto.trabajador.Trabajador;
import com.yepeto.trabajador.TrabajadorRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InstalacionService {

    private final PedidoRepository pedidoRepository;
    private final InstalacionRepository instalacionRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final SolicitudEstadoService estadoService;

    @Transactional(readOnly = true)
    public List<Resumen> listar() {
        return pedidoRepository
                .findBySolicitudEstados(List.of(EstadoTrabajo.TERMINADA, EstadoTrabajo.EN_INSTALACION))
                .stream()
                .filter(Pedido::isRequiereInstalacion)
                .map(p -> {
                    Solicitud s = p.getCotizacion().getSolicitud();
                    Instalacion i = instalacionRepository.findByPedidoId(p.getId()).orElse(null);
                    return new Resumen(p.getId(), s.getCodigo(), s.getCliente().getNombre(), mueble(s),
                            i != null ? i.getFechaProgramada() : null,
                            i != null ? i.getHorario() : null, s.getEstado());
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public Ficha ficha(Long pedidoId) {
        return toFicha(pedido(pedidoId));
    }

    @Transactional
    public Ficha programar(Long pedidoId, ProgramarRequest req, String username) {
        Pedido p = pedido(pedidoId);
        Solicitud s = p.getCotizacion().getSolicitud();
        if (!p.isRequiereInstalacion()) {
            throw error("Este pedido no requiere instalación");
        }
        if (s.getEstado() != EstadoTrabajo.TERMINADA && s.getEstado() != EstadoTrabajo.EN_INSTALACION) {
            throw error("El mueble aún no está terminado");
        }
        Trabajador t = trabajador(username);
        Instalacion i = instalacionRepository.findByPedidoId(pedidoId).orElseGet(() -> {
            Instalacion nueva = new Instalacion();
            nueva.setPedido(p);
            return nueva;
        });
        i.setTrabajador(t);
        i.setFechaProgramada(req.fechaProgramada());
        i.setHorario(req.horario());
        i.setDireccion((req.direccion() != null && !req.direccion().isBlank())
                ? req.direccion() : s.getCliente().getDireccion());
        instalacionRepository.save(i);

        if (s.getEstado() == EstadoTrabajo.TERMINADA) {
            estadoService.cambiar(s, EstadoTrabajo.EN_INSTALACION,
                    "Instalación programada para el " + req.fechaProgramada(), t);
        }
        return toFicha(p);
    }

    @Transactional
    public Ficha confirmar(Long pedidoId, ConfirmarRequest req, String username) {
        Pedido p = pedido(pedidoId);
        Solicitud s = p.getCotizacion().getSolicitud();
        if (s.getEstado() != EstadoTrabajo.EN_INSTALACION) {
            throw error("Primero programa la instalación");
        }
        Trabajador t = trabajador(username);
        Instalacion i = instalacionRepository.findByPedidoId(pedidoId)
                .orElseThrow(() -> error("Primero programa la instalación"));
        i.setFechaRealizada(LocalDateTime.now());
        i.setConformidadCliente(Boolean.TRUE.equals(req.conformidadCliente()));
        i.setObservaciones(req.observaciones());
        estadoService.cambiar(s, EstadoTrabajo.ENTREGADA, "Instalación realizada y mueble entregado", t);
        return toFicha(p);
    }

    // ---------- auxiliares ----------
    private ResponseStatusException error(String msg) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
    }

    private Pedido pedido(Long id) {
        return pedidoRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
    }

    private Trabajador trabajador(String username) {
        return trabajadorRepository.findByUsername(username).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no válido"));
    }

    private String mueble(Solicitud s) {
        return s.getProducto() != null ? s.getProducto().getNombre() : "Mueble a medida";
    }

    private Ficha toFicha(Pedido p) {
        Solicitud s = p.getCotizacion().getSolicitud();
        Instalacion i = instalacionRepository.findByPedidoId(p.getId()).orElse(null);
        var c = s.getCliente();
        return new Ficha(p.getId(), s.getCodigo(), s.getEstado(), mueble(s),
                c.getNombre(), c.getTelefono(), c.getDireccion(),
                i != null ? i.getFechaProgramada() : null,
                i != null ? i.getHorario() : null,
                i != null ? i.getDireccion() : null,
                i != null && i.getTrabajador() != null ? i.getTrabajador().getNombre() : null,
                i != null ? i.getFechaRealizada() : null,
                i != null ? i.getConformidadCliente() : null,
                i != null ? i.getObservaciones() : null);
    }
}