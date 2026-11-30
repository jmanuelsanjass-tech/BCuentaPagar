package com.ejemplo.proveedor.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DetalleCompraResponse(
    Long idDetalleCompra,
    Long idCompra,
    Long idProducto,
    Integer cantidad,
    BigDecimal costoUnitario,
    BigDecimal subtotal,
    LocalDateTime fechaAuditoria) {
}