package com.yepeto.fabricacion;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.yepeto.fabricacion.FabricacionDtos.*;
import com.yepeto.fabricacion.FabricacionDtos.AvanceDto;
import com.yepeto.fabricacion.FabricacionDtos.AvanceRequest;
import com.yepeto.fabricacion.FabricacionDtos.Ficha;
import com.yepeto.fabricacion.FabricacionDtos.PedidoResumen;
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
public class FabricacionService {

    private final PedidoRepository pedidoRepository;
    private final FabricacionRepository fabricacionRepository;
    private final AvanceFabricacionRepository avanceRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final SolicitudEstadoService estadoService;

    @Transactional(readOnly = true)
    public List<PedidoResumen> listar() {
        return pedidoRepository
                .findBySolicitudEstados(List.of(EstadoTrabajo.ACEPTADA, EstadoTrabajo.EN_FABRICACION))
                .stream()
                .map(p -> {
                    Solicitud s = p.getCotizacion().getSolicitud();
                    Fabricacion f = fabricacionRepository.findByPedidoId(p.getId()).orElse(null);
                    return new PedidoResumen(p.getId(), s.getCodigo(), mueble(s), p.getFechaLimite(),
                            s.getEstado(), f != null ? f.getPorcentajeAvance() : 0);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public Ficha ficha(Long pedidoId) {
        return toFicha(pedido(pedidoId));
    }

    @Transactional
    public Ficha registrarAvance(Long pedidoId, AvanceRequest req, String username) {
        Pedido p = pedido(pedidoId);
        Solicitud s = p.getCotizacion().getSolicitud();
        if (s.getEstado() != EstadoTrabajo.ACEPTADA && s.getEstado() != EstadoTrabajo.EN_FABRICACION) {
            throw error("Este pedido no está en fabricación");
        }
        Trabajador t = trabajador(username);
        Fabricacion f = fabricacion(p);

        AvanceFabricacion a = new AvanceFabricacion();
        a.setFabricacion(f);
        a.setTrabajador(t);
        a.setEtapa(req.etapa().trim());
        a.setPorcentaje(req.porcentaje());
        a.setObservaciones(req.observaciones());
        avanceRepository.save(a);

        if (f.getFechaInicio() == null) f.setFechaInicio(LocalDateTime.now());
        f.setEtapaActual(a.getEtapa());
        f.setPorcentajeAvance(req.porcentaje());

        if (s.getEstado() == EstadoTrabajo.ACEPTADA) {
            estadoService.cambiar(s, EstadoTrabajo.EN_FABRICACION, "Inicia la fabricación", t);
        }
        return toFicha(p);
    }

    @Transactional
    public Ficha terminar(Long pedidoId, String username) {
        Pedido p = pedido(pedidoId);
        Solicitud s = p.getCotizacion().getSolicitud();
        if (s.getEstado() != EstadoTrabajo.EN_FABRICACION) {
            throw error("Registra al menos un avance antes de marcar el mueble como terminado");
        }
        Trabajador t = trabajador(username);
        Fabricacion f = fabricacion(p);
        f.setFechaFin(LocalDateTime.now());
        f.setEtapaActual("Terminado");
        f.setPorcentajeAvance(100);
        estadoService.cambiar(s, EstadoTrabajo.TERMINADA, "Mueble terminado", t);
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

    private Fabricacion fabricacion(Pedido p) {
        return fabricacionRepository.findByPedidoId(p.getId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El pedido no tiene ficha de fabricación"));
    }

    private String mueble(Solicitud s) {
        return s.getProducto() != null ? s.getProducto().getNombre() : "Mueble a medida";
    }

    private Ficha toFicha(Pedido p) {
        Solicitud s = p.getCotizacion().getSolicitud();
        Fabricacion f = fabricacion(p);
        var avances = avanceRepository.findByFabricacionIdOrderByFechaDesc(f.getId()).stream()
                .map(a -> new AvanceDto(a.getFecha(), a.getEtapa(), a.getPorcentaje(),
                        a.getObservaciones(), a.getTrabajador().getNombre()))
                .toList();
        return new Ficha(p.getId(), s.getCodigo(), mueble(s), p.getFechaLimite(), s.getEstado(),
                s.getMedidasAproximadas(), s.getColor(), s.getAcabado(), s.getDistribucion(),
                s.getCantidadCompartimentos(), s.getTipoPuertas(), s.getAccesorios(),
                s.getObservaciones(), p.getCotizacion().getMaterialesDefinidos(),
                f.getEtapaActual(), f.getPorcentajeAvance(), avances);
    }
}