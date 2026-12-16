package com.yepeto.trabajador;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class TrabajadorDtos {
    private TrabajadorDtos() {}

    public record RolDto(Long id, String nombre) {}

    public record TrabajadorDto(Long id, String nombre, String ci, String telefono,
                                String correo, String username, Long rolId, String rol,
                                boolean activo) {}

    public record TrabajadorRequest(@NotBlank String nombre, @NotBlank String ci,
                                    String telefono, String correo,
                                    @NotBlank String username, String password,
                                    @NotNull Long rolId) {}

    public record ActivoRequest(@NotNull Boolean activo) {}
}