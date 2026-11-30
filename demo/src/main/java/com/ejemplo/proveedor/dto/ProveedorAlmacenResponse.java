package com.ejemplo.proveedor.dto;

import java.time.LocalDateTime;

public record ProveedorAlmacenResponse(
    Long idProveedorAlmacen,
    Long idProveedor,
    String nombreProveedor,
    Long idAlmacen,
    String nombreAlmacen,
    Boolean proveedorPreferente,
    Integer plazoEntregaDias,
    String observaciones,
    Boolean activo,
    LocalDateTime creadoEn) {
}