package com.yepeto.solicitud;

import java.security.SecureRandom;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.yepeto.catalogo.Producto;
import com.yepeto.catalogo.ProductoRepository;
import com.yepeto.cliente.Cliente;
import com.yepeto.cliente.ClienteRepository;
import com.yepeto.solicitud.dto.SeguimientoResponse;
import com.yepeto.solicitud.dto.SolicitudCreadaResponse;
import com.yepeto.solicitud.dto.SolicitudRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SolicitudService {

    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final SecureRandom random = new SecureRandom();

    private final SolicitudRepository solicitudRepository;
    private final HistorialEstadoRepository historialRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;

    @Transactional
    public SolicitudCreadaResponse crear(SolicitudRequest req) {
        Producto producto = null;
        if (req.productoId() != null) {
            producto = productoRepository.findByIdAndDisponibleTrue(req.productoId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "El producto no existe o ya no está disponible"));
        } else if (req.observaciones() == null || req.observaciones().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Describe el mueble que necesitas");
        }

        String telefono = req.telefono().trim();
        Cliente cliente = clienteRepository.findFirstByTelefonoOrderByIdAsc(telefono)
                .orElseGet(Cliente::new);
        if (cliente.getId() == null) {
            cliente.setNombre(req.nombre().trim());
            cliente.setTelefono(telefono);
        }
        if (vacio(cliente.getCorreo())) cliente.setCorreo(req.correo());
        if (vacio(cliente.getDireccion())) cliente.setDireccion(req.direccion());
        clienteRepository.save(cliente);

        Solicitud s = new Solicitud();
        s.setCodigo(generarCodigo());
        s.setCliente(cliente);
        s.setProducto(producto);
        s.setTipo(producto != null ? TipoSolicitud.ESTANDAR : TipoSolicitud.A_MEDIDA);
        s.setEstado(EstadoTrabajo.RECIBIDA);
        s.setMedidasAproximadas(req.medidasAproximadas());
        s.setColor(req.color());
        s.setDistribucion(req.distribucion());
        s.setCantidadCompartimentos(req.cantidadCompartimentos());
        s.setTipoPuertas(req.tipoPuertas());
        s.setAccesorios(req.accesorios());
        s.setAcabado(req.acabado());
        s.setObservaciones(req.observaciones());
        solicitudRepository.save(s);

        HistorialEstado h = new HistorialEstado();
        h.setSolicitud(s);
        h.setEstadoNuevo(EstadoTrabajo.RECIBIDA);
        h.setObservacion("Solicitud registrada por el cliente");
        historialRepository.save(h);

        return new SolicitudCreadaResponse(s.getCodigo(), s.getEstado());
    }

    private static boolean vacio(String s) {
        return s == null || s.isBlank();
    }

    @Transactional(readOnly = true)
    public SeguimientoResponse seguimiento(String codigo) {
        Solicitud s = solicitudRepository.findByCodigo(codigo.trim().toUpperCase())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe una solicitud con ese código"));

        var historial = historialRepository.findBySolicitudIdOrderByFechaAsc(s.getId()).stream()
                .map(h -> new SeguimientoResponse.Cambio(h.getFecha(), h.getEstadoNuevo(), h.getObservacion()))
                .toList();

        String mueble = (s.getProducto() != null) ? s.getProducto().getNombre() : "Mueble a medida";
        return new SeguimientoResponse(s.getCodigo(), s.getEstado(), mueble, s.getFechaRegistro(), historial);
    }

    private String generarCodigo() {
        String codigo;
        do {
            StringBuilder sb = new StringBuilder("YEP-");
            for (int i = 0; i < 6; i++) {
                sb.append(ALFABETO.charAt(random.nextInt(ALFABETO.length())));
            }
            codigo = sb.toString();
        } while (solicitudRepository.existsByCodigo(codigo));
        return codigo;
    }
}