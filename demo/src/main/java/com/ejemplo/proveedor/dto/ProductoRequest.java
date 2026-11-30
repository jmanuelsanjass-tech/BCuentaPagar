package com.ejemplo.proveedor.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProductoRequest(

    @NotBlank @Size(max = 20) String codigoBarras,
    @NotBlank @Size(max = 150) String nombre,
    String descripcion,
    String categoria,
    @NotNull @DecimalMin(value = "0.00", inclusive = false) @Digits(integer = 10, fraction = 2) BigDecimal precio,
    @Min(0) Integer stock,
    @Pattern(regexp = "activo|inactivo") @Size(max = 20) String estado,

    Long idProveedor,
    @Size(max = 50) String codigoProducto,
    @Size(max = 100) String marca,
    @Size(max = 20) String unidadMedida,
    Boolean activo,
    String usuarioAuditoria,
    byte[] qrCode

) {
    public ProductoRequest(String codigoBarras, String nombre, String descripcion, String categoria,
            BigDecimal precio, Integer stock, String estado, Long idProveedor) {
        this(codigoBarras, nombre, descripcion, categoria, precio, stock, estado, idProveedor,
                null, null, null, null, null, null);
    }
}