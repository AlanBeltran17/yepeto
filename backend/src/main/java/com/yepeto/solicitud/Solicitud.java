package com.yepeto.solicitud;

import java.time.LocalDateTime;

import com.yepeto.catalogo.Producto;
import com.yepeto.cliente.Cliente;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "solicitud")
@Getter @Setter
public class Solicitud {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoSolicitud tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoTrabajo estado = EstadoTrabajo.RECIBIDA;

    @Column(name = "medidas_aproximadas", length = 100)
    private String medidasAproximadas;

    @Column(length = 50)
    private String color;

    @Column(length = 255)
    private String distribucion;

    @Column(name = "cantidad_compartimentos")
    private Integer cantidadCompartimentos;

    @Column(name = "tipo_puertas", length = 50)
    private String tipoPuertas;

    @Column(length = 255)
    private String accesorios;

    @Column(length = 100)
    private String acabado;

    @Column(columnDefinition = "text")
    private String observaciones;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro = LocalDateTime.now();
}