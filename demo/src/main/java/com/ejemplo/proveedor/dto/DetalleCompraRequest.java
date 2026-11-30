package com.ejemplo.proveedor.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DetalleCompraRequest(
    @NotNull Long idCompra,
    @NotNull Long idProducto,
    @NotNull @Positive Integer cantidad,
    @NotNull @DecimalMin(value = "0.01") @Digits(integer = 12, fraction = 2) BigDecimal costoUnitario) {
}