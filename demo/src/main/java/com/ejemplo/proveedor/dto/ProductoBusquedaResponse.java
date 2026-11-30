package com.ejemplo.proveedor.dto;

import java.math.BigDecimal;

public record ProductoBusquedaResponse(
    Long idProducto,
    String codigoProducto,
    String codigoBarras,
    String nombre,
    String descripcion,
    String categoria,
    BigDecimal precio,
        Integer stock) {
    public ProductoBusquedaResponse(Long idProducto, String codigoBarras, String nombre,
            String descripcion, BigDecimal precio, Integer stock) {
        this(idProducto, null, codigoBarras, nombre, descripcion, null, precio, stock);
    }

    public ProductoBusquedaResponse(Long idProducto, String codigoBarras, String nombre,
            String descripcion, String categoria, BigDecimal precio, Integer stock) {
        this(idProducto, null, codigoBarras, nombre, descripcion, categoria, precio, stock);
    }
}
