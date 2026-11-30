package com.ejemplo.proveedor.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CompraRequest(
    @NotBlank @Size(max = 30) String folioCompra,
    @NotNull Long idProveedor,
    LocalDate fechaCompra,
    @DecimalMin("0.00") @Digits(integer = 12, fraction = 2) BigDecimal iva,
    @Pattern(regexp = "CONTADO|CREDITO|TRANSFERENCIA|TARJETA") @Size(max = 30) String metodoPago,
    @Pattern(regexp = "PENDIENTE|RECIBIDA|CANCELADA|PAGADA") @Size(max = 20) String estatus,
    String observaciones) {
}