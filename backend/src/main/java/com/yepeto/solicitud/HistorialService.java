package com.yepeto.solicitud;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.yepeto.cotizacion.CotizacionRepository;
import com.yepeto.cotizacion.EstadoCotizacion;
import com.yepeto.solicitud.dto.HistorialItem;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HistorialService {

    private static final Set<EstadoTrabajo> CONCLUIDOS =
            EnumSet.of(EstadoTrabajo.ENTREGADA, EstadoTrabajo.RECHAZADA, EstadoTrabajo.CANCELADA);

    private final SolicitudRepository solicitudRepository;
    private final HistorialEstadoRepository historialRepository;
    private final CotizacionRepository cotizacionRepository;

    @Transactional(readOnly = true)
    public List<HistorialItem> listar(String estado, LocalDate desde, LocalDate hasta, String q) {
        Set<EstadoTrabajo> estados = resolver(estado);
        String f = (q == null) ? "" : q.trim().toLowerCase();

        Map<Long, LocalDateTime> cierre = new HashMap<>();
        for (Object[] r : historialRepository.ultimaFechaPorSolicitud()) {
            cierre.put((Long) r[0], (LocalDateTime) r[1]);
        }
        Map<Long, BigDecimal> montos = new HashMap<>();
        for (Object[] r : cotizacionRepository.montosPorEstado(EstadoCotizacion.ACEPTADA)) {
            montos.put((Long) r[0], (BigDecimal) r[1]);
        }

        return solicitudRepository.findAllConDetalle().stream()
                .filter(s -> estados.contains(s.getEstado()))
                .filter(s -> f.isEmpty()
                        || s.getCliente().getNombre().toLowerCase().contains(f)
                        || s.getCliente().getTelefono().contains(f)
                        || s.getCodigo().toLowerCase().contains(f))
                .map(s -> new HistorialItem(s.getId(), s.getCodigo(),
                        s.getCliente().getNombre(), s.getCliente().getTelefono(),
                        s.getProducto() != null ? s.getProducto().getNombre() : "Mueble a medida",
                        s.getEstado(), s.getFechaRegistro(),
                        cierre.getOrDefault(s.getId(), s.getFechaRegistro()),
                        montos.get(s.getId())))
                .filter(i -> desde == null || !i.fechaCierre().toLocalDate().isBefore(desde))
                .filter(i -> hasta == null || !i.fechaCierre().toLocalDate().isAfter(hasta))
                .sorted(Comparator.comparing(HistorialItem::fechaCierre, Comparator.reverseOrder()))
                .toList();
    }

    private Set<EstadoTrabajo> resolver(String estado) {
        if (estado == null || estado.isBlank() || estado.equals("CONCLUIDOS")) return CONCLUIDOS;
        if (estado.equals("TODAS")) return EnumSet.allOf(EstadoTrabajo.class);
        try {
            return EnumSet.of(EstadoTrabajo.valueOf(estado));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado no válido");
        }
    }
}