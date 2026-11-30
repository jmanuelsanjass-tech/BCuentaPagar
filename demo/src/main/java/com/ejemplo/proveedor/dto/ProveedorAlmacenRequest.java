package com.ejemplo.proveedor.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProveedorAlmacenRequest(
    @NotNull Long idProveedor,
    @NotNull Long idAlmacen,
    Boolean proveedorPreferente,
    @Min(0) Integer plazoEntregaDias,
    @Size(max = 250) String observaciones,
    Boolean activo) {
}