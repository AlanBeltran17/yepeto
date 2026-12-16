package com.yepeto.solicitud;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.yepeto.solicitud.dto.HistorialItem;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/panel/historial")
@RequiredArgsConstructor
public class HistorialController {

    private final HistorialService service;

    @GetMapping
    public List<HistorialItem> listar(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) String q) {
        return service.listar(estado, desde, hasta, q);
    }
}