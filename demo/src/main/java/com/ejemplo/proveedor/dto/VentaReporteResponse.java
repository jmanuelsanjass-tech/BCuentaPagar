package com.ejemplo.proveedor.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VentaReporteResponse(
    Long ventaId,
    LocalDateTime fechaVenta,
    Long clienteId,
    String clienteNombre,
    Long proveedorId,
    String proveedorNombre,
    Long productoId,
    String productoNombre,
    String codigoBarras,
    Integer cantidad,
    BigDecimal precioUnitario,
    BigDecimal subtotal,
    BigDecimal descuento,
    BigDecimal iva,
    BigDecimal total,
    String estado) {
}
