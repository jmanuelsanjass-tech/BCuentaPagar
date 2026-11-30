package com.ejemplo.proveedor.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CompraResponse(
    Long idCompra,
    String folioCompra,
    Long idProveedor,
    LocalDate fechaCompra,
    BigDecimal subtotal,
    BigDecimal iva,
    BigDecimal total,
    String metodoPago,
    String estatus,
    String observaciones,
    LocalDateTime fechaAuditoria,
    String usuarioAuditoria) {
}