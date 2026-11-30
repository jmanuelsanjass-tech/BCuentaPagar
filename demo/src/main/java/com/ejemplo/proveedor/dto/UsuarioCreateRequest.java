package com.ejemplo.proveedor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Set;
import java.util.UUID;

public record UsuarioCreateRequest(
    @NotBlank @Size(max = 100) String username,
    @NotBlank @Size(max = 255) String password,
    Boolean activo,
    UUID empresaId,
    Set<@NotNull @Positive Long> roles) {
}
