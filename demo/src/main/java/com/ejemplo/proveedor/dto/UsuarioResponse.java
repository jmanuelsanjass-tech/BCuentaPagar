package com.ejemplo.proveedor.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record UsuarioResponse(
    Long idUsuario,
    String username,
    boolean activo,
    LocalDateTime fechaAlta,
    UUID empresaId,
    List<RolResponse> roles) {
}
